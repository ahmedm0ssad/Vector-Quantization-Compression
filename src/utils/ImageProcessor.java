package vectorquantization.utils;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import vectorquantization.model.Block;

/**
 * Utility class for image processing operations related to vector quantization.
 */
public class ImageProcessor {
    
    /**
     * Loads an image from a file and converts it to grayscale.
     * 
     * @param filePath The path to the image file
     * @return A 2D array representing the grayscale image
     * @throws IOException If the image cannot be read
     */
    public double[][] loadAndConvertToGrayscale(String filePath) throws IOException {
        BufferedImage image = ImageIO.read(new File(filePath));
        int width = image.getWidth();
        int height = image.getHeight();
        
        double[][] grayscaleImage = new double[height][width];
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                
                // Convert RGB to grayscale using the luminance method
                double grayValue = 0.299 * color.getRed() + 
                                  0.587 * color.getGreen() + 
                                  0.114 * color.getBlue();
                
                grayscaleImage[y][x] = grayValue;
            }
        }
        
        return grayscaleImage;
    }
    
    /**
     * Divides an image into blocks of the specified size.
     * If the image dimensions are not multiples of the block size,
     * the image is padded with zeros.
     * 
     * @param image The image to divide
     * @param blockSize The size of each block
     * @return A list of blocks
     */
    public List<Block> divideIntoBlocks(double[][] image, int blockSize) {
        int height = image.length;
        int width = image[0].length;
        
        // Calculate the number of blocks in each dimension
        int blockRowCount = height / blockSize + (height % blockSize == 0 ? 0 : 1);
        int blockColCount = width / blockSize + (width % blockSize == 0 ? 0 : 1);
        
        List<Block> blocks = new ArrayList<>();
        
        // For each block position
        for (int blockRow = 0; blockRow < blockRowCount; blockRow++) {
            for (int blockCol = 0; blockCol < blockColCount; blockCol++) {
                // Extract the block data
                double[][] blockData = new double[blockSize][blockSize];
                
                // For each pixel in the block
                for (int i = 0; i < blockSize; i++) {
                    for (int j = 0; j < blockSize; j++) {
                        // Calculate the position in the original image
                        int row = blockRow * blockSize + i;
                        int col = blockCol * blockSize + j;
                        
                        // If the position is within the image, copy the pixel value
                        // Otherwise, use zero (padding)
                        if (row < height && col < width) {
                            blockData[i][j] = image[row][col];
                        } else {
                            blockData[i][j] = 0.0;
                        }
                    }
                }
                
                blocks.add(new Block(blockData));
            }
        }
        
        return blocks;
    }
    
    /**
     * Saves a grayscale image to a file.
     * 
     * @param image The grayscale image
     * @param filePath The path to save the image to
     * @throws IOException If the image cannot be written
     */
    public void saveGrayscaleImage(double[][] image, String filePath) throws IOException {
        int height = image.length;
        int width = image[0].length;
        
        BufferedImage outputImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Clamp values to [0, 255]
                int pixelValue = (int) Math.min(255, Math.max(0, image[y][x]));
                int rgb = (pixelValue << 16) | (pixelValue << 8) | pixelValue;
                outputImage.setRGB(x, y, rgb);
            }
        }
        
        // Determine the format from the file extension
        String format = filePath.substring(filePath.lastIndexOf('.') + 1);
        ImageIO.write(outputImage, format, new File(filePath));
    }
}