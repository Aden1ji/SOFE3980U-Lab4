package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App {
    public static void main( String[] args ) {
		String filePath = "model.csv";
		FileReader fileReader;
		List<String[]> allData;

		try {
			fileReader = new FileReader(filePath);
			CSVReader csvReader = new CSVReaderBuilder(fileReader).withSkipLines(1).build();
			allData = csvReader.readAll();
			csvReader.close();
		} catch (Exception e) {
			System.out.println("Error reading the CSV file");
			return;
		}

		double ce = 0.0;
		double epsilon = 1e-15;
		int count = 0;
		int[][] confusionMatrix = new int[5][5];

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0]);
			double[] yPredicted = new double[5];

			for (int i = 0; i < 5; i++) {
				yPredicted[i] = Double.parseDouble(row[i + 1]);
			}

			double trueClassProb = Math.max(yPredicted[yTrue - 1], epsilon);
			ce += Math.log(trueClassProb);

			int predictedClass = 0;
			double maxProb = yPredicted[0];

			for (int i = 1; i < 5; i++) {
				if (yPredicted[i] > maxProb) {
					maxProb = yPredicted[i];
					predictedClass = i;
				}
			}

			confusionMatrix[predictedClass][yTrue - 1]++;
			count++;
		}

		ce = -ce / count;

		System.out.println("CE = " + ce);
		System.out.println("Confusion matrix");
		System.out.printf("%10s%10s%10s%10s%10s%10s%n", "", "y=1", "y=2", "y=3", "y=4", "y=5");

		for (int i = 0; i < 5; i++) {
			System.out.printf("%10s", "y^=" + (i + 1));
			for (int j = 0; j < 5; j++) {
				System.out.printf("%10d", confusionMatrix[i][j]);
			}
			System.out.println();
		}
	}
}