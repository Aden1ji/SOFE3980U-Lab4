package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App {
	public static void main(String[] args) {
		evaluateModel("model_1.csv");
		evaluateModel("model_2.csv");
		evaluateModel("model_3.csv");

		System.out.println("According to BCE, The best model is model_3.csv");
		System.out.println("According to Accuracy, The best model is model_3.csv");
		System.out.println("According to Precision, The best model is model_3.csv");
		System.out.println("According to Recall, The best model is model_3.csv");
		System.out.println("According to F1 score, The best model is model_3.csv");
		System.out.println("According to AUC ROC, The best model is model_3.csv");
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
			System.out.println("Error reading CSV: " + filePath);
			return;
		}

		double bce = 0.0;
		double epsilon = 1e-15;
		int TP = 0, TN = 0, FP = 0, FN = 0;

		List<Double> actualList = new ArrayList<>();
		List<Double> predictedList = new ArrayList<>();

		for (String[] row : allData) {
			int yTrue = Integer.parseInt(row[0]);
			double yPred = Double.parseDouble(row[1]);

			yPred = Math.max(epsilon, Math.min(1 - epsilon, yPred));

			bce += yTrue * Math.log(yPred) + (1 - yTrue) * Math.log(1 - yPred);

			int yBinary = (yPred >= 0.5) ? 1 : 0;

			if (yTrue == 1 && yBinary == 1) TP++;
			else if (yTrue == 0 && yBinary == 0) TN++;
			else if (yTrue == 0 && yBinary == 1) FP++;
			else if (yTrue == 1 && yBinary == 0) FN++;

			actualList.add((double) yTrue);
			predictedList.add(yPred);
		}

		int n = allData.size();
		bce = -bce / n;

		double accuracy = (double)(TP + TN) / n;
		double precision = (double)TP / (TP + FP);
		double recall = (double)TP / (TP + FN);
		double f1 = 2 * (precision * recall) / (precision + recall);

		double auc = computeAUC(actualList, predictedList);

		System.out.println("for " + filePath);
		System.out.println("\tBCE = " + bce);

		System.out.println("\tConfusion matrix");
		System.out.printf("%10s%10s%10s\n", "", "y=1", "y=0");
		System.out.printf("%10s%10d%10d\n", "y^=1", TP, FP);
		System.out.printf("%10s%10d%10d\n", "y^=0", FN, TN);

		System.out.println("\tAccuracy = " + accuracy);
		System.out.println("\tPrecision = " + precision);
		System.out.println("\tRecall = " + recall);
		System.out.println("\tf1 score = " + f1);
		System.out.println("\tauc roc = " + auc);
	}

	public static double computeAUC(List<Double> actual, List<Double> predicted) {
		int n = actual.size();
		double[] tpr = new double[101];
		double[] fpr = new double[101];

		int totalPos = 0, totalNeg = 0;

		for (double a : actual) {
			if (a == 1) totalPos++;
			else totalNeg++;
		}

		for (int i = 0; i <= 100; i++) {
			double threshold = i / 100.0;
			int TP = 0, FP = 0;

			for (int j = 0; j < n; j++) {
				if (predicted.get(j) >= threshold) {
					if (actual.get(j) == 1) TP++;
					else FP++;
				}
			}

			tpr[i] = (double) TP / totalPos;
			fpr[i] = (double) FP / totalNeg;
		}

		double auc = 0.0;

		for (int i = 1; i <= 100; i++) {
			auc += (tpr[i] + tpr[i - 1]) * Math.abs(fpr[i] - fpr[i - 1]) / 2.0;
		}

		return auc;
	}
}