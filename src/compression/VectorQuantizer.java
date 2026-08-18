package vectorquantization.compression;


import java.util.List;
import vectorquantization.model.Block;
import vectorquantization.model.CompressionResult;
import vectorquantization.utils.ImageProcessor;

/**
 * Main class for the vector quantization compression algorithm.
 * This class coordinates the entire compression process.
 */
public class VectorQuantizer {
    private final ImageProcessor imageProcessor;
    private final LBGAlgorithm lbgAlgorithm;
    
    /**
     * Constructs a new VectorQuantizer with the specified components.
     * 
     * @param imageProcessor The image processor for handling image operations
     */
    public VectorQuantizer(ImageProcessor imageProcessor) {
        this.imageProcessor = imageProcessor;
        this.lbgAlgorithm = new LBGAlgorithm();
    }
    
    /**
     * Compresses an image using vector quantization.
     * 
     * @param image The input grayscale image as a 2D array
     * @param blockSize The size of blocks for compression
     * @param codebookSize The number of code vectors in the codebook
     * @return A CompressionResult containing compressed data and metrics
     */
    public CompressionResult compress(double[][] image, int blockSize, int codebookSize) {
        // Step 1: Divide the image into blocks
        List<Block> imageBlocks = imageProcessor.divideIntoBlocks(image, blockSize);
        
        // Step 2: Build the codebook using the LBG algorithm
        Codebook codebook = lbgAlgorithm.buildCodebook(imageBlocks, codebookSize, blockSize);
        
        // Step 3: Quantize each block by replacing it with the closest code vector
        int[] blockIndices = new int[imageBlocks.size()];
        for (int i = 0; i < imageBlocks.size(); i++) {
            int closestIndex = codebook.findClosestCodeVectorIndex(imageBlocks.get(i));
            blockIndices[i] = closestIndex;
        }
        
        // Step 4: Reconstruct the image
        double[][] reconstructedImage = reconstructImage(blockIndices, codebook, image.length, image[0].length, blockSize);
        
        // Step 5: Calculate metrics
        double mse = calculateMSE(image, reconstructedImage);
        double compressionRatio = calculateCompressionRatio(image, blockIndices, codebook, blockSize);
        
        // Create and return the compression result
        return new CompressionResult(
            blockIndices,
            codebook,
            reconstructedImage,
            mse,
            compressionRatio
        );
    }
    
    /**
     * Reconstructs an image from compressed data.
     * 
     * @param blockIndices The indices of code vectors for each block
     * @param codebook The codebook used for compression
     * @param imageHeight The height of the original image
     * @param imageWidth The width of the original image
     * @param blockSize The size of blocks used for compression
     * @return The reconstructed image
     */
    public double[][] reconstructImage(int[] blockIndices, Codebook codebook, 
                                     int imageHeight, int imageWidth, int blockSize) {
        // Create a new image with the original dimensions
        double[][] reconstructed = new double[imageHeight][imageWidth];
        
        // Calculate the number of blocks in each dimension
        int blockRowCount = imageHeight / blockSize + (imageHeight % blockSize == 0 ? 0 : 1);
        int blockColCount = imageWidth / blockSize + (imageWidth % blockSize == 0 ? 0 : 1);
        
        int blockIndex = 0;
        // For each block position
        for (int blockRow = 0; blockRow < blockRowCount; blockRow++) {
            for (int blockCol = 0; blockCol < blockColCount; blockCol++) {
                // Get the code vector for this block
                Block codeVector = codebook.getCodeVector(blockIndices[blockIndex]);
                
                // Calculate the position in the image
                int startRow = blockRow * blockSize;
                int startCol = blockCol * blockSize;
                
                // Copy the code vector data to the reconstructed image
                for (int i = 0; i < blockSize; i++) {
                    for (int j = 0; j < blockSize; j++) {
                        // Make sure we don't go outside the image boundaries
                        if (startRow + i < imageHeight && startCol + j < imageWidth) {
                            reconstructed[startRow + i][startCol + j] = codeVector.getData()[i][j];
                        }
                    }
                }
                
                blockIndex++;
            }
        }
        
        return reconstructed;
    }
    
    /**
     * Calculates the Mean Squared Error between the original and reconstructed images.
     * 
     * @param original The original image
     * @param reconstructed The reconstructed image
     * @return The MSE value
     */
    private double calculateMSE(double[][] original, double[][] reconstructed) {
        int height = original.length;
        int width = original[0].length;
        double sumSquaredError = 0.0;
        
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                double error = original[i][j] - reconstructed[i][j];
                sumSquaredError += error * error;
            }
        }
        
        return sumSquaredError / (height * width);
    }
    
    /**
     * Calculates the compression ratio.
     * 
     * @param original The original image
     * @param blockIndices The compressed block indices
     * @param codebook The codebook
     * @param blockSize The block size
     * @return The compression ratio
     */
    private double calculateCompressionRatio(double[][] original, int[] blockIndices, 
                                           Codebook codebook, int blockSize) {
        // Calculate the original size in bits (assuming 8 bits per pixel)
        int originalSize = original.length * original[0].length * 8;
        
        // Calculate the compressed size:
        // 1. Size of the codebook: codebook size * block size^2 * 8 bits per value
        int codebookSize = codebook.size() * blockSize * blockSize * 8;
        
        // 2. Size of the indices: log2(codebook size) bits per index * number of indices
        int bitsPerIndex = (int) Math.ceil(Math.log(codebook.size()) / Math.log(2));
        int indicesSize = blockIndices.length * bitsPerIndex;
        
        // Total compressed size
        int compressedSize = codebookSize + indicesSize;
        
        // Compression ratio
        return (double) originalSize / compressedSize;
    }
}