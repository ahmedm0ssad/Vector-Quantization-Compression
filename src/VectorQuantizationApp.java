package vectorquantization;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;
import vectorquantization.compression.VectorQuantizer;
import vectorquantization.model.CompressionResult;
import vectorquantization.utils.ImageProcessor;

/**
 * Main application class for the Vector Quantization image compression program.
 * This class provides a command-line interface for the user to compress images.
 */
public class VectorQuantizationApp {
    
    public static void main(String[] args) {
        // Create the components - outside try block as they don't need explicit closing
        ImageProcessor imageProcessor = new ImageProcessor();
        VectorQuantizer vectorQuantizer = new VectorQuantizer(imageProcessor);
        
        // Use try-with-resources to ensure Scanner is properly closed
        try (Scanner scanner = new Scanner(System.in)) {
            // Get input image path
            System.out.print("Enter path to the input image: ");
            String inputPath = scanner.nextLine();
            
            // Validate input file existence
            File inputFile = new File(inputPath);
            if (!inputFile.exists() || !inputFile.isFile()) {
                System.err.println("Error: Input file does not exist.");
                return;
            }
            
            // Get output image path
            System.out.print("Enter path for the output image: ");
            String outputPath = scanner.nextLine();
            
            // Get block size
            System.out.print("Enter block size (e.g., 4 for 4x4 blocks): ");
            int blockSize = scanner.nextInt();
            
            // Validate block size
            if (blockSize <= 0) {
                System.err.println("Error: Block size must be positive.");
                return;
            }
            
            // Get codebook size
            System.out.print("Enter codebook size (must be a power of 2, e.g., 16, 32, 64, 128): ");
            int codebookSize = scanner.nextInt();
            
            // Validate codebook size
            if (codebookSize <= 0 || (codebookSize & (codebookSize - 1)) != 0) {
                System.err.println("Error: Codebook size must be a positive power of 2.");
                return;
            }
            
            // Load and convert image to grayscale
            System.out.println("Loading and converting image to grayscale...");
            double[][] originalImage = imageProcessor.loadAndConvertToGrayscale(inputPath);
            System.out.println("Image loaded. Dimensions: " + originalImage[0].length + "x" + originalImage.length);
            
            // Compress the image
            System.out.println("Compressing image with Vector Quantization...");
            System.out.println("Block Size: " + blockSize + "x" + blockSize);
            System.out.println("Codebook Size: " + codebookSize + " code vectors");
            
            long startTime = System.currentTimeMillis();
            CompressionResult result = vectorQuantizer.compress(originalImage, blockSize, codebookSize);
            long endTime = System.currentTimeMillis();
            
            // Save the reconstructed image
            System.out.println("Saving reconstructed image...");
            imageProcessor.saveGrayscaleImage(result.getReconstructedImage(), outputPath);
            
            // Print metrics
            System.out.println("\nCompression completed in " + (endTime - startTime) / 1000.0 + " seconds.");
            System.out.println(result.getMetricsSummary());
            
            System.out.println("\nOriginal image saved at: " + inputPath);
            System.out.println("Reconstructed image saved at: " + outputPath);
            
            // No need to explicitly close scanner - try-with-resources handles it
            
        } catch (IOException e) {
            System.err.println("Error processing image: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Runs the compression with specified parameters and reports on the results.
     * This method can be used for testing different parameter combinations.
     * 
     * @param inputPath Path to the input image
     * @param outputPath Path for the output image
     * @param blockSize Block size for compression
     * @param codebookSize Codebook size for compression
     * @return The compression result
     * @throws IOException If there's an error processing the image
     */
    public static CompressionResult runTest(String inputPath, String outputPath, 
                                          int blockSize, int codebookSize) throws IOException {
        ImageProcessor imageProcessor = new ImageProcessor();
        VectorQuantizer vectorQuantizer = new VectorQuantizer(imageProcessor);
        
        // Load and convert image to grayscale
        double[][] originalImage = imageProcessor.loadAndConvertToGrayscale(inputPath);
        
        // Compress the image
        CompressionResult result = vectorQuantizer.compress(originalImage, blockSize, codebookSize);
        
        // Save the reconstructed image
        imageProcessor.saveGrayscaleImage(result.getReconstructedImage(), outputPath);
        
        return result;
    }
}