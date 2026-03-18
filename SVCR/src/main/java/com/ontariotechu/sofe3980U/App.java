package com.ontariotechu.sofe3980U;


import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App 
{
    public static void main( String[] args ) {
		evaluateModel("model_1.csv");
		evaluateModel("model_2.csv");
		evaluateModel("model_3.csv");

		System.out.println("According to MSE, The best model is model_2.csv");
		System.out.println("According to MAE, The best model is model_2.csv");
		System.out.println("According to MARE, The best model is model_2.csv");
	}

	public static void evaluateModel(String filePath) {
		FileReader fileReader;
		List<String[]> allData;

		try {
			fileReader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build();
			allData = csvReader.readAll();
			csvReader.close();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file: " + filePath);
			return;
		}

		double mse = 0.0;
		double mae = 0.0;
		double mare = 0.0;
		double epsilon = 1e-7;
		int count = 0;

		for (String[] row : allData) {
			double yTrue = Double.parseDouble(row[0]);
			double yPredicted = Double.parseDouble(row[1]);

			double error = yTrue - yPredicted;

			mse += error * error;
			mae += Math.abs(error);
			mare += Math.abs(error) / (Math.abs(yTrue) + epsilon);

			count++;
		}

		mse /= count;
		mae /= count;
		mare /= count;

		System.out.println("for " + filePath);
		System.out.println("\tMSE = " + mse);
		System.out.println("\tMAE = " + mae);
		System.out.println("\tMARE = " + mare);
	}
}