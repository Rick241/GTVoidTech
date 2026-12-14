package ricky.ceu.gtvoidtech;

import java.awt.image.BufferedImage;
import java.io.File;

import javax.imageio.ImageIO;

public class TextureGenerator {

    public static void main(String[] args) throws Exception {
        File dir = new File("src/main/resources/assets/gtvoidtech/textures/blocks");
        if (!dir.exists()) dir.mkdirs();

        generateGargantuaDisk(new File(dir, "black_hole_disk.png"), 512);
        System.out.println("Текстура Гаргантюа создана!");
    }

    private static void generateGargantuaDisk(File out, int size) throws Exception {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        double center = size / 2.0;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                double dx = (x - center) / center;
                double dy = (y - center) / center;
                double r = Math.hypot(dx, dy);

                if (r < 0.28 || r > 0.99) {
                    img.setRGB(x, y, 0x00000000);
                    continue;
                }

                // 1. Тонкое фотонное кольцо у самого горизонта событий (r ~ 0.30)
                double photonRing = Math.exp(-Math.pow((r - 0.305) / 0.008, 2)) * 0.85;

                // 2. Яркое кольцо Эйнштейна (основное гало вокруг ядра, r ~ 0.38 - 0.46)
                double einsteinRing = Math.exp(-Math.pow((r - 0.41) / 0.045, 2)) * 1.0;

                // 3. Концентрические кольца гравитационной линзы на периферии (r > 0.52)
                double rippleFade = Math.max(0.0, 1.0 - (r - 0.50) / 0.48);
                double ripples = Math.pow(0.5 + 0.5 * Math.sin(r * 95.0), 4) * rippleFade * 0.55;

                double alpha = Math.min(1.0, photonRing + einsteinRing + ripples);

                // Бело-золотистый оттенок как на референсе
                int red = 255;
                int green = (int) (245 - 20 * r);
                int blue = (int) (220 - 40 * r);
                int a = (int) (alpha * 255);

                img.setRGB(x, y, (a << 24) | (red << 16) | (green << 8) | blue);
            }
        }
        ImageIO.write(img, "PNG", out);
    }
}
