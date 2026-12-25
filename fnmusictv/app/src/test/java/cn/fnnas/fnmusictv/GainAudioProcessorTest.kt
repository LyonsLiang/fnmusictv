package cn.fnnas.fnmusictv

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import cn.fnnas.fnmusictv.player.GainAudioProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class GainAudioProcessorTest {

    private fun processor(encoding: Int = C.ENCODING_PCM_16BIT): GainAudioProcessor {
        val processor = GainAudioProcessor()
        processor.configure(AudioProcessor.AudioFormat(44_100, 2, encoding))
        // BaseAudioProcessor 在 configure() 后还没有把 pending 格式落到 inputAudioFormat，
        // 真实管线是 configure() → flush() → queueInput()；测试要按同样的顺序走。
        processor.flush()
        return processor
    }

    private fun bufferOf(vararg samples: Short): ByteBuffer {
        val buffer = ByteBuffer.allocateDirect(samples.size * 2).order(ByteOrder.nativeOrder())
        samples.forEach { buffer.putShort(it) }
        buffer.flip()
        return buffer
    }

    @Test
    fun zeroDbIsBitExactPassthrough() {
        val processor = processor()
        val source = bufferOf(1234, -4321, 0, 32767)
        processor.queueInput(source)
        val output = processor.output
        assertEquals(8, output.remaining())
        val read = ShortArray(4)
        output.order(ByteOrder.nativeOrder()).asShortBuffer().get(read)
        assertTrue(read.contentEquals(shortArrayOf(1234, -4321, 0, 32767)))
    }

    @Test
    fun gainDoublesSamplesAtSixDb() {
        val processor = processor()
        processor.setGainDb(6.02f) // ≈ ×2
        processor.queueInput(bufferOf(1000, -1000, 4000, 0))
        val read = ShortArray(4)
        processor.output.order(ByteOrder.nativeOrder()).asShortBuffer().get(read)
        // 6.02dB 的浮点增益是 1.99986，量化误差允许 ±1 LSB。
        assertTrue(abs(read[0] - 2000) <= 1)
        assertTrue(abs(read[1] + 2000) <= 1)
        assertTrue(abs(read[2] - 8000) <= 1)
        assertEquals(0, read[3].toInt())
    }

    @Test
    fun gainClampsToFullScaleInsteadOfOverflowing() {
        val processor = processor()
        processor.setGainDb(20f)
        processor.queueInput(bufferOf(32767, -32768, 30000, -30000))
        val read = ShortArray(4)
        processor.output.order(ByteOrder.nativeOrder()).asShortBuffer().get(read)
        assertTrue("sample=${read[0]}", read[0] in 32000..32767)
        assertTrue("sample=${read[1]}", read[1] <= -32000)
        // 限制器会把持续超限的样本压回 0.99 满幅附近，但绝不允许溢出回绕成反相。
        assertTrue("sample=${read[2]}", read[2] > 0)
        assertTrue("sample=${read[3]}", read[3] < 0)
    }

    @Test
    fun constantGainIsAppliedToFloatEncoding() {
        val processor = processor(C.ENCODING_PCM_FLOAT)
        processor.setGainDb(6.02f)
        val buffer = ByteBuffer.allocateDirect(8).order(ByteOrder.nativeOrder())
        buffer.putFloat(0.25f).putFloat(-0.25f).flip()
        processor.queueInput(buffer)
        val read = FloatArray(2)
        processor.output.order(ByteOrder.nativeOrder()).asFloatBuffer().get(read)
        assertEquals(0.5f, read[0], 0.001f)
        assertEquals(-0.5f, read[1], 0.001f)
    }
}
