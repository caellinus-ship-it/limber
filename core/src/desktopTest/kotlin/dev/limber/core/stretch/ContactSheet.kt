package dev.limber.core.stretch

import dev.limber.core.figure.Figure
import dev.limber.core.figure.Joint
import dev.limber.core.figure.Rig
import dev.limber.core.map.Pt
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Font
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.Ellipse2D
import java.awt.geom.Line2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Authoring aid, not a product test: draws every stretch's key pose (solid) over
 * its first keyframe (ghost) into core/build/figures/contact-sheet.png, so poses
 * can be checked by eye. Run: ./gradlew :core:desktopTest --tests '*ContactSheet*'
 */
class ContactSheet {

    private val cell = 240
    private val columns = 6
    private val far = Color(0xA12C2C)
    private val near = Color(0xC54D4D)
    private val propGrey = Color(0x6B6B70)

    @Test
    fun renderContactSheet() {
        val stretches = StretchLibrary.all
        val rows = (stretches.size + columns - 1) / columns
        val img = BufferedImage(columns * cell, rows * cell, BufferedImage.TYPE_INT_RGB)
        val g = img.createGraphics()
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = Color(0x0F0F10)
        g.fillRect(0, 0, img.width, img.height)
        stretches.forEachIndexed { i, s ->
            val ox = (i % columns) * cell
            val oy = (i / columns) * cell
            g.color = Color(0x1C1C1E)
            g.fillRect(ox + 2, oy + 2, cell - 4, cell - 4)
            val key = Rig.solve(s.keyPose)
            val ghost = Rig.solve(s.keyframes.first().pose)
            val ground = oy + cell - 44
            val scale = 0.95f
            val cx = ox + cell / 2f
            g.color = Color(0x3A3A3D)
            g.drawLine(ox + 10, ground, ox + cell - 10, ground)
            if (s.keyframes.size > 1) drawFigure(g, ghost, cx, ground.toFloat(), scale, alpha = 60)
            for (p in s.props) drawProp(g, p, key, cx, ground.toFloat(), scale)
            drawFigure(g, key, cx, ground.toFloat(), scale, alpha = 255)
            g.color = Color(0xE8E8EA)
            g.font = Font(Font.SANS_SERIF, Font.PLAIN, 12)
            g.drawString(s.name, ox + 10, oy + cell - 24)
            g.color = Color(0x8A8A8F)
            g.drawString("${s.kind.name.lowercase()} · ${s.seconds}s${if (s.sides == Sides.BOTH) " · each side" else ""}", ox + 10, oy + cell - 10)
        }
        g.dispose()
        val out = File("build/figures/contact-sheet.png").apply { parentFile.mkdirs() }
        ImageIO.write(img, "png", out)
        assertEquals(rows * cell, ImageIO.read(out).height)
    }

    private fun drawFigure(g: Graphics2D, f: Figure, cx: Float, ground: Float, scale: Float, alpha: Int) {
        val pelvis = f.joints.getValue(Joint.PELVIS)
        fun p(j: Joint): Pt {
            val q = f.joints.getValue(j)
            return Pt(cx + (q.x - pelvis.x) * scale, ground + q.y * scale)
        }
        fun limb(a: Joint, b: Joint, width: Float, color: Color) {
            g.color = Color(color.red, color.green, color.blue, alpha)
            g.stroke = BasicStroke(width * scale, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            val pa = p(a)
            val pb = p(b)
            g.draw(Line2D.Float(pa.x, pa.y, pb.x, pb.y))
        }
        for ((side, color) in listOf("R" to far, "L" to near)) {
            if (side == "L") {
                limb(Joint.PELVIS, Joint.CHEST, 16f, far)
                val h = p(Joint.HEAD)
                g.color = Color(near.red, near.green, near.blue, alpha)
                val r = Rig.HEAD_RADIUS * scale
                g.fill(Ellipse2D.Float(h.x - r, h.y - r, 2 * r, 2 * r))
            }
            limb(Joint.valueOf("HIP_$side"), Joint.valueOf("KNEE_$side"), 13f, color)
            limb(Joint.valueOf("KNEE_$side"), Joint.valueOf("ANKLE_$side"), 11f, color)
            limb(Joint.valueOf("ANKLE_$side"), Joint.valueOf("TOE_$side"), 7f, color)
            limb(Joint.valueOf("SHOULDER_$side"), Joint.valueOf("ELBOW_$side"), 10f, color)
            limb(Joint.valueOf("ELBOW_$side"), Joint.valueOf("HAND_$side"), 9f, color)
        }
    }

    private fun drawProp(g: Graphics2D, prop: Prop, f: Figure, cx: Float, ground: Float, scale: Float) {
        val pelvis = f.joints.getValue(Joint.PELVIS)
        fun p(j: Joint): Pt {
            val q = f.joints.getValue(j)
            return Pt(cx + (q.x - pelvis.x) * scale, ground + q.y * scale)
        }
        val at = p(prop.at)
        g.color = propGrey
        when (prop.kind) {
            PropKind.WALL, PropKind.DOOR_FRAME -> g.fillRect((at.x + 6).toInt(), (ground - 190 * scale).toInt(), 8, (190 * scale).toInt())
            PropKind.STEP, PropKind.CHAIR -> g.fillRect((at.x - 22).toInt(), (at.y + 4).toInt(), 44, (ground - at.y - 4).toInt().coerceAtLeast(2))
            PropKind.BAND -> {
                val to = p(prop.to ?: prop.at)
                g.stroke = BasicStroke(2f)
                g.draw(Line2D.Float(at.x, at.y, to.x, to.y))
            }
            PropKind.ROLLER -> g.fill(Ellipse2D.Float(at.x - 12, ground - 24, 24f, 24f))
            PropKind.BALL -> g.fill(Ellipse2D.Float(at.x - 6, ground - 12, 12f, 12f))
            PropKind.MAT -> g.fillRect((at.x - 90).toInt(), (ground - 3).toInt(), 180, 3)
        }
    }
}
