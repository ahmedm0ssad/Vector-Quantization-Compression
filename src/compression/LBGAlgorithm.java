package vectorquantization.compression;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import vectorquantization.model.Block;

/**
 * Implementation of the Linde-Buzo-Gray (LBG) algorithm for Vector Quantization.
 * This algorithm builds a codebook of representative vectors through iterative refinement.
 */
public class LBGAlgorithm {
    private static final double SPLITTING_EPSILON = 0.01;
    private static final int MAX_ITERATIONS = 100;
    private static final double CONVERGENCE_THRESHOLD = 0.0001;
    
    private final Random random = new Random();
    
    /**
     * Builds a codebook of the specified size using the LBG algorithm.
     * 
     * @param trainingVectors The training vectors used to build the codebook
     * @param codebookSize The desired size of the codebook (should be a power of 2)
     * @param blockSize The size of blocks in the codebook
     * @return The generated codebook
     */
    public Codebook buildCodebook(List<Block> trainingVectors, int codebookSize, int blockSize) {
        // Validate inputs
        if (trainingVectors.isEmpty()) {
            throw new IllegalArgumentException("Training vectors list cannot be empty");
        }
        
        if (codebookSize <= 0 || (codebookSize & (codebookSize - 1)) != 0) {
            throw new IllegalArgumentException("Codebook size must be a positive power of 2");
        }
        
        // Calculate the centroid of all training vectors to create initial codebook
        Block centroid = calculateCentroid(trainingVectors, blockSize);
        Codebook codebook = new Codebook(blockSize);
        codebook.addCodeVector(centroid);
        
        // Split and refine until we reach the desired codebook size
        while (codebook.size() < codebookSize) {
            splitCodeVectors(codebook);
            refineCodebook(codebook, trainingVectors);
        }
        
        return codebook;
    }
    
    /**
     * Splits each code vector in the codebook into two slightly perturbed vectors.
     * 
     * @param codebook The codebook to split
     */
    private void splitCodeVectors(Codebook codebook) {
        List<Block> currentCodeVectors = codebook.getAllCodeVectors();
        Codebook newCodebook = new Codebook(currentCodeVectors.get(0).getBlockSize());
        
        for (Block vector : currentCodeVectors) {
            // Create two new vectors by adding/subtracting a small perturbation
            Block vector1 = perturbVector(vector, SPLITTING_EPSILON);
            Block vector2 = perturbVector(vector, -SPLITTING_EPSILON);
            
            newCodebook.addCodeVector(vector1);
            newCodebook.addCodeVector(vector2);
        }
        
        // Replace old codebook with new split codebook
        for (int i = 0; i < newCodebook.size(); i++) {
            if (i < codebook.size()) {
                // Replace existing code vector
                codebook.getCodeVector(i).getData()[0][0] = newCodebook.getCodeVector(i).getData()[0][0];
            } else {
                // Add new code vector
                codebook.addCodeVector(newCodebook.getCodeVector(i));
            }
        }
    }
    
    /**
     * Creates a perturbed version of a vector by adding a small epsilon.
     * 
     * @param vector The original vector
     * @param epsilon The perturbation value
     * @return A new perturbed vector
     */
    private Block perturbVector(Block vector, double epsilon) {
        Block newVector = vector.copy();
        int blockSize = vector.getBlockSize();
        
        for (int i = 0; i < blockSize; i++) {
            for (int j = 0; j < blockSize; j++) {
                double value = newVector.getData()[i][j];
                // Add a small random perturbation
                newVector.getData()[i][j] = value * (1 + epsilon * (random.nextDouble() * 0.2 + 0.9));
            }
        }
        
        return newVector;
    }
    
    /**
     * Refines the codebook using the K-means algorithm.
     * 
     * @param codebook The codebook to refine
     * @param trainingVectors The training vectors
     */
    private void refineCodebook(Codebook codebook, List<Block> trainingVectors) {
        double previousDistortion = Double.MAX_VALUE;
        double currentDistortion;
        
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            // Cluster assignment: partition training vectors based on closest code vector
            List<List<Block>> clusters = assignToClusters(trainingVectors, codebook);
            
            // Codebook update: recalculate centroids
            updateCodebook(codebook, clusters);
            
            // Calculate distortion
            currentDistortion = calculateDistortion(trainingVectors, codebook);
            
            // Check for convergence
            double improvement = (previousDistortion - currentDistortion) / previousDistortion;
            if (improvement < CONVERGENCE_THRESHOLD && iteration > 0) {
                break;
            }
            
            previousDistortion = currentDistortion;
        }
    }
    
    /**
     * Assigns training vectors to clusters based on the closest code vector.
     * 
     * @param trainingVectors The training vectors
     * @param codebook The current codebook
     * @return A list of clusters, where each cluster is a list of blocks
     */
    private List<List<Block>> assignToClusters(List<Block> trainingVectors, Codebook codebook) {
        List<List<Block>> clusters = new ArrayList<>();
        
        // Initialize empty clusters
        for (int i = 0; i < codebook.size(); i++) {
            clusters.add(new ArrayList<>());
        }
        
        // Assign each training vector to the closest code vector
        for (Block vector : trainingVectors) {
            int closestIndex = codebook.findClosestCodeVectorIndex(vector);
            clusters.get(closestIndex).add(vector);
        }
        
        return clusters;
    }
    
    /**
     * Updates the codebook by recalculating the centroid of each cluster.
     * 
     * @param codebook The codebook to update
     * @param clusters The clusters of training vectors
     */
    private void updateCodebook(Codebook codebook, List<List<Block>> clusters) {
        int blockSize = codebook.getCodeVector(0).getBlockSize();
        
        for (int i = 0; i < clusters.size(); i++) {
            List<Block> cluster = clusters.get(i);
            
            // If cluster is not empty, update the code vector to the new centroid
            if (!cluster.isEmpty()) {
                Block centroid = calculateCentroid(cluster, blockSize);
                // Update the code vector data with the centroid data
                Block codeVector = codebook.getCodeVector(i);
                double[][] centroidData = centroid.getData();
                double[][] codeVectorData = codeVector.getData();
                
                for (int y = 0; y < blockSize; y++) {
                    for (int x = 0; x < blockSize; x++) {
                        codeVectorData[y][x] = centroidData[y][x];
                    }
                }
            }
        }
    }
    
    /**
     * Calculates the centroid of a set of blocks.
     * 
     * @param blocks The blocks to calculate the centroid for
     * @param blockSize The size of the blocks
     * @return The centroid block
     */
    private Block calculateCentroid(List<Block> blocks, int blockSize) {
        if (blocks.isEmpty()) {
            throw new IllegalArgumentException("Cannot calculate centroid of empty block list");
        }
        
        // Initialize centroid with zeros
        double[][] centroidData = new double[blockSize][blockSize];
        
        // Sum all blocks
        for (Block block : blocks) {
            double[][] data = block.getData();
            for (int i = 0; i < blockSize; i++) {
                for (int j = 0; j < blockSize; j++) {
                    centroidData[i][j] += data[i][j];
                }
            }
        }
        
        // Divide by the number of blocks to get the average
        for (int i = 0; i < blockSize; i++) {
            for (int j = 0; j < blockSize; j++) {
                centroidData[i][j] /= blocks.size();
            }
        }
        
        return new Block(centroidData);
    }
    
    /**
     * Calculates the average distortion (MSE) between training vectors and their closest code vectors.
     * 
     * @param trainingVectors The training vectors
     * @param codebook The codebook
     * @return The average distortion
     */
    private double calculateDistortion(List<Block> trainingVectors, Codebook codebook) {
        double totalDistortion = 0.0;
        
        for (Block vector : trainingVectors) {
            Block closestCodeVector = codebook.findClosestCodeVector(vector);
            double distance = vector.distanceTo(closestCodeVector);
            totalDistortion += distance * distance;
        }
        
        return totalDistortion / trainingVectors.size();
    }
}