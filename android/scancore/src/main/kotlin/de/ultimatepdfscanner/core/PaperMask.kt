package de.ultimatepdfscanner.core

import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfPoint
import org.opencv.core.Scalar
import org.opencv.imgproc.Imgproc
import kotlin.math.max

/**
 * fork: the page mask sometimes takes in a large piece of the table (measured on the user's M52
 * photos: dark wood below the left page). The edge dewarp then follows the table's outline and
 * bends the page. What is much darker than the paper, or clearly coloured, is taken out.
 */
object PaperMask {
    private const val DARK = 0.45 // below this share of the paper's brightness it is not paper
    private const val MIN_TRIM = 0.08 // smaller differences: the mask stays as it is
    private const val MIN_KEPT = 0.4 // less left than this: the estimate is wrong, keep the mask
    private const val MIN_PART = 0.1 // pieces smaller than this share of the mask are dropped

    fun trim(spread: Mat, mask: Mat): Mat = matScope {
        if (spread.channels() != 3) return@matScope mask.clone()
        val (small, _) = downscale(spread, 700)
        track(small)
        val m = mat(); Imgproc.resize(mask, m, small.size(), 0.0, 0.0, Imgproc.INTER_NEAREST)
        val ycc = mat(); Imgproc.cvtColor(small, ycc, Imgproc.COLOR_BGR2YCrCb)
        val ch = ArrayList<Mat>(); Core.split(ycc, ch); ch.forEach { track(it) }
        val level = histPercentile(histogram(ch[0], m), 75.0)
        val cr = mat().also { ch[1].convertTo(it, CvType.CV_32F, 1.0, -128.0) }
        val cb = mat().also { ch[2].convertTo(it, CvType.CV_32F, 1.0, -128.0) }
        val chroma = mat(); Core.magnitude(cr, cb, chroma)
        val grey = mat(); Imgproc.threshold(chroma, grey, Enhance.PAPER_CHROMA, 255.0, Imgproc.THRESH_BINARY_INV)
        grey.convertTo(grey, CvType.CV_8U)
        val paper = mat(); Imgproc.threshold(ch[0], paper, DARK * level, 255.0, Imgproc.THRESH_BINARY)
        Core.bitwise_and(paper, grey, paper)
        Core.bitwise_and(paper, m, paper)
        // cut thin bridges to reflections on the table, then fill print and pictures inside the pages
        val k = max(3, odd(max(small.rows(), small.cols()) / 80))
        Imgproc.morphologyEx(paper, paper, Imgproc.MORPH_OPEN, kernel(k))
        Imgproc.morphologyEx(paper, paper, Imgproc.MORPH_CLOSE, kernel(odd(k * 3)))
        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(paper, contours, mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)
        val total = Core.countNonZero(m).toDouble()
        val filled = track(Mat.zeros(small.size(), CvType.CV_8U))
        Imgproc.drawContours(filled, contours.filter { Imgproc.contourArea(it) >= MIN_PART * total }, -1, Scalar(255.0), -1)
        contours.forEach { track(it) }
        Core.bitwise_and(filled, m, filled)
        val kept = Core.countNonZero(filled) / max(total, 1.0)
        if (kept > 1 - MIN_TRIM || kept < MIN_KEPT) return@matScope mask.clone()
        val full = mat(); Imgproc.resize(filled, full, mask.size(), 0.0, 0.0, Imgproc.INTER_NEAREST)
        Mat().also { Core.bitwise_and(full, mask, it) }
    }
}
