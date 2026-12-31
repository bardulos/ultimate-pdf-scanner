package de.ultimatepdfscanner.core

import org.opencv.core.Core
import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.core.Rect
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

class BarTest {
    @BeforeTest fun init() = TestSupport.init()

    @Test fun titleBarWithWhiteLetteringStaysDark() {
        val page = TestSupport.makePage(fill = true)
        val w = page.cols(); val h = page.rows()
        val bar = Rect(w / 8, h / 3, w * 3 / 4, w / 30)
        Imgproc.rectangle(page, Rect(bar.x, bar.y - 40, bar.width, bar.height + 80), Scalar(page.get(5, 5)), -1) // free paper around
        Imgproc.rectangle(page, bar, Scalar(120.0, 120.0, 120.0), -1)
        Imgproc.putText(page, "PRINCIPLES FOR DESIGNING MULTIMEDIA MATERIAL", Point(bar.x + 40.0, bar.y + bar.height * 0.72),
            Imgproc.FONT_HERSHEY_SIMPLEX, bar.height / 50.0, Scalar(235.0, 235.0, 235.0), 2)
        val out = Enhance.enhance(page, Mode.COLOR)
        val mean = Core.mean(Enhance.toGray(out).submat(bar)).`val`[0]
        assertTrue(mean < 170, "bar bleached: $mean")
        val beside = Enhance.toGray(out).submat(Rect(5, bar.y, 30, bar.height))
        assertTrue(Core.mean(beside).`val`[0] > 200, "paper beside the bar darkened")
    }
}
