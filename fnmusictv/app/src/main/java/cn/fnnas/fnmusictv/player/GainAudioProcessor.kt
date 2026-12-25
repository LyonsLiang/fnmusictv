package cn.fnnas.fnmusictv.player

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 软件 PCM 增益：解码后、送进 AudioTrack 前对样本做乘法，只提升本应用自己的输出响度，
 * 不改变电视全局音量。与「回声台」的 `SoftwareGainAudioProcessor` 同一思路，代码重写。
 *
 * 与回声台的差异：这里用**无前瞻的峰值限制器**代替他们的前瞻限制器（少 5ms 延迟，
 * 换流/定位时不需要吐尾巴），极端增益下瞬态仍可能有轻微失真，但不会削波成方波。
 *
 * 0 dB 时逐字节直通（位精确），避免 24/32 位素材经过 float 往返。
 */
@androidx.annotation.OptIn(UnstableApi::class)
class GainAudioProcessor : BaseAudioProcessor() {

    /** 线性增益系数；1.0 = 原始音量。播放线程读、控制线程写，float 写入是原子的。 */
    @Volatile
    private var gain = 1f

    /** 限制器当前的压缩系数（1 = 不压缩）。 */
    private var limiter = 1f

    /** 设置增益（dB）；0 或负值表示关闭。 */
    fun setGainDb(db: Float) {
        gain = if (db <= 0f) 1f else 10f.pow(db / 20f)
        if (gain == 1f) limiter = 1f
    }

    /**
     * 声明「本处理器活跃、且输出格式 = 输入格式」。
     *
     * 必须覆写：`BaseAudioProcessor` 默认返回 `NOT_SET`，`isActive()` 会因此为 false，
     * 整条处理器会被 `AudioProcessingPipeline` 静默剔除（队列输入永远不会被调用）。
     */
    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        limiter = 1f
        return inputAudioFormat
    }

    override fun onFlush() {
        limiter = 1f
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val size = inputBuffer.remaining()
        if (size == 0) return
        val currentGain = gain
        val encoding = inputAudioFormat.encoding
        val channels = inputAudioFormat.channelCount.coerceAtLeast(1)
        val bytesPerSample = bytesPerSample(encoding)
        val frameBytes = bytesPerSample * channels
        if (currentGain == 1f || bytesPerSample == 0 || frameBytes <= 0 || size % frameBytes != 0) {
            // 关闭增益 / 不认识的编码：原样透传（不猜字节序）。
            val passthrough = replaceOutputBuffer(size)
            passthrough.put(inputBuffer)
            passthrough.flip()
            return
        }
        inputBuffer.order(ByteOrder.nativeOrder())
        val output = replaceOutputBuffer(size)
        output.order(ByteOrder.nativeOrder())
        applyGain(inputBuffer, output, encoding, channels, bytesPerSample, currentGain, size / frameBytes)
        // 绝对位置读写不会推进 position，两边都要自己收尾。
        inputBuffer.position(inputBuffer.limit())
        output.position(size)
        output.flip()
    }

    private fun applyGain(
        input: ByteBuffer,
        output: ByteBuffer,
        encoding: Int,
        channels: Int,
        bytesPerSample: Int,
        gain: Float,
        frames: Int,
    ) {
        val start = input.position()
        val frameBytes = bytesPerSample * channels
        for (frame in 0 until frames) {
            val base = start + frame * frameBytes
            // 先算这一帧的峰值，再决定限制器要不要压（无前瞻：本帧立即生效，不会溢出）。
            var peak = 0f
            for (channel in 0 until channels) {
                val scaled = abs(readSample(input, base + channel * bytesPerSample, encoding) * gain)
                if (scaled > peak) peak = scaled
            }
            if (peak > 0.99f) {
                limiter = minOf(limiter, 0.99f / peak)
            } else {
                limiter += (1f - limiter) * 0.0004f
            }
            val applied = gain * limiter
            for (channel in 0 until channels) {
                val offset = base + channel * bytesPerSample
                writeSample(output, offset, encoding, readSample(input, offset, encoding) * applied)
            }
        }
    }

    private fun bytesPerSample(encoding: Int): Int = when (encoding) {
        C.ENCODING_PCM_8BIT -> 1
        C.ENCODING_PCM_16BIT -> 2
        C.ENCODING_PCM_24BIT -> 3
        C.ENCODING_PCM_32BIT, C.ENCODING_PCM_FLOAT -> 4
        else -> 0
    }

    /** 读取一个归一化到 [-1, 1] 的样本（绝对位置，不改变 buffer 的 position）。 */
    private fun readSample(buffer: ByteBuffer, index: Int, encoding: Int): Float = when (encoding) {
        C.ENCODING_PCM_8BIT -> ((buffer.get(index).toInt() and 0xFF) - 128) / 128f
        C.ENCODING_PCM_16BIT -> buffer.getShort(index) / 32768f
        C.ENCODING_PCM_24BIT -> {
            val raw = (buffer.get(index).toInt() and 0xFF) or
                ((buffer.get(index + 1).toInt() and 0xFF) shl 8) or
                ((buffer.get(index + 2).toInt() and 0xFF) shl 16)
            ((raw shl 8) shr 8) / 8388608f
        }

        C.ENCODING_PCM_32BIT -> buffer.getInt(index) / 2147483648f
        else -> buffer.getFloat(index)
    }

    /** 把 [-1, 1] 的样本写回原编码。 */
    private fun writeSample(buffer: ByteBuffer, index: Int, encoding: Int, value: Float) {
        val clamped = max(-1f, minOf(1f, value))
        when (encoding) {
            C.ENCODING_PCM_8BIT -> {
                val sample = (clamped * 127f).roundToInt().coerceIn(-128, 127)
                buffer.put(index, (sample + 128).toByte())
            }

            C.ENCODING_PCM_16BIT -> {
                buffer.putShort(index, (clamped * 32767f).roundToInt().coerceIn(-32768, 32767).toShort())
            }

            C.ENCODING_PCM_24BIT -> {
                val sample = (clamped * 8388607f).roundToInt().coerceIn(-8388608, 8388607)
                buffer.put(index, (sample and 0xFF).toByte())
                buffer.put(index + 1, ((sample shr 8) and 0xFF).toByte())
                buffer.put(index + 2, ((sample shr 16) and 0xFF).toByte())
            }

            C.ENCODING_PCM_32BIT -> {
                val sample = (clamped.toDouble() * 2147483647.0).toLong()
                    .coerceIn(Int.MIN_VALUE.toLong() + 1, Int.MAX_VALUE.toLong())
                buffer.putInt(index, sample.toInt())
            }

            C.ENCODING_PCM_FLOAT -> buffer.putFloat(index, clamped)
        }
    }
}
