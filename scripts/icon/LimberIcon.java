import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Draws Limber's placeholder app icon: a side-stretching figure in the sinew
 * red on the app's dark background. Replaces YogaBase's icon, which was pose art
 * of unclear licensing. Run through scripts/icon/make-icons.sh.
 *
 * Usage: java LimberIcon.java <full|foreground|round> <size> <out.png>
 *   full       opaque square, figure at full size (iOS, macOS, desktop)
 *   foreground transparent, figure shrunk into Android's adaptive-icon safe zone
 *   round      figure on a dark circle, transparent corners (legacy Android round icon)
 */
public class LimberIcon {
    static final Color BACKGROUND = new Color(0x0E0F12);
    static final Color RED = new Color(0xC54D4D);
    static final Color RED_DARK = new Color(0xA12C2C);

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        int size = Integer.parseInt(args[1]);
        boolean opaque = mode.equals("full");
        BufferedImage img = new BufferedImage(size, size, opaque ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double s = size / 1024.0;
        if (opaque) {
            g.setColor(BACKGROUND);
            g.fillRect(0, 0, size, size);
        } else if (mode.equals("round")) {
            g.setColor(BACKGROUND);
            g.fill(new Ellipse2D.Double(0, 0, size, size));
        }
        // Figure drawn in a 1024 box; the Android foreground keeps it inside the 66% safe zone.
        double scale = mode.equals("foreground") ? 0.62 : mode.equals("round") ? 0.78 : 0.86;
        g.translate(size / 2.0, size / 2.0);
        g.scale(s * scale, s * scale);
        g.translate(-512, -512);
        g.setStroke(new BasicStroke(78f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Legs, planted wide.
        g.setColor(RED_DARK);
        Path2D legs = new Path2D.Double();
        legs.moveTo(330, 930);
        legs.lineTo(470, 690);
        legs.lineTo(620, 930);
        g.draw(legs);

        // Torso bending to the left, and the arm reaching over the head into the stretch.
        g.setColor(RED);
        Path2D torso = new Path2D.Double();
        torso.moveTo(470, 690);
        torso.quadTo(500, 520, 600, 400);
        g.draw(torso);
        Path2D arm = new Path2D.Double();
        arm.moveTo(600, 400);
        arm.curveTo(640, 220, 430, 110, 250, 250);
        g.draw(arm);

        // Head, tucked under the reaching arm.
        g.fill(new Ellipse2D.Double(625, 245, 150, 150));
        g.dispose();
        ImageIO.write(img, "png", new File(args[2]));
    }
}
