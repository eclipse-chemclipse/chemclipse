/*******************************************************************************
 * Copyright (c) 2025, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.math3.util.Precision;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorSpectrumMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorSpectrumSignal;

import jakarta.activation.UnsupportedDataTypeException;

public class ScanReaderNMR {

	private static final Logger logger = Logger.getLogger(ScanReaderNMR.class);

	private static final String COMMENT_MARKER = "$$";
	private static final String HEADER_MARKER = "##";

	private static final String XUNITS = "##XUNITS=";
	private static final String YUNITS = "##YUNITS=";

	private static final String FIRSTX = "##FIRSTX=";
	private static final String LASTX = "##LASTX=";
	private static final String DELTAX = "##DELTAX=";
	private static final String XFACTOR = "##XFACTOR=";
	private static final String YFACTOR = "##YFACTOR=";
	private static final String NPOINTS = "##NPOINTS=";
	private static final String FIRSTY = "##FIRSTY=";
	private static final String XYDATA = "##XYDATA=";

	/*
	 * ASDF compression (JCAMP-DX 4.24, 5.x):
	 * SQZ replaces the leading digit and sign of a value,
	 * DIF encodes the difference to the previous value,
	 * DUP repeats the previous value or difference.
	 */
	private static final String SQZ_POSITIVE = "@ABCDEFGHI";
	private static final String SQZ_NEGATIVE = "@abcdefghi";
	private static final String DIF_POSITIVE = "%JKLMNOPQR";
	private static final String DIF_NEGATIVE = "%jklmnopqr";
	private static final String DUP = "@STUVWXYZs";
	/*
	 * An AFFN exponent needs an explicit sign, otherwise it can't be told apart from a following SQZ 'E'.
	 */
	private static final Pattern TOKEN = Pattern.compile("[@A-Ia-i%J-Rj-rS-Zs][0-9.]*|[+-]?(?:[0-9]+\\.?[0-9]*|\\.[0-9]+)(?:[eE][+-][0-9]+)?");

	private record DataLine(double x, List<Double> y, boolean endsWithDifference) {
	}

	public IComplexSignalMeasurement<?> read(File file) throws IOException {

		VendorSpectrumMeasurement measurement = new VendorSpectrumMeasurement();

		double firstX = 0;
		double firstY = 0;
		double lastX = 0;
		double deltaX = 0;
		double xFactor = 1;
		double yFactor = 1;
		int nPoints = 0;
		boolean xyData = false;
		DataLine previousLine = null;
		double x = 0;

		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
			String line;
			while((line = bufferedReader.readLine()) != null) {
				if(line.contains(COMMENT_MARKER)) {
					line = line.substring(0, line.indexOf(COMMENT_MARKER));
				}
				if(line.startsWith(HEADER_MARKER)) {
					xyData = false;
				}
				if(line.startsWith(NPOINTS)) {
					nPoints = Integer.parseInt(line.replace(NPOINTS, "").trim());
				}
				if(line.startsWith(FIRSTX)) {
					firstX = Double.parseDouble(line.replace(FIRSTX, "").trim());
				}
				if(line.startsWith(FIRSTY)) {
					firstY = Double.parseDouble(line.replace(FIRSTY, "").trim());
				}
				if(line.startsWith(LASTX)) {
					lastX = Double.parseDouble(line.replace(LASTX, "").trim());
				}
				if(line.startsWith(DELTAX)) {
					deltaX = Double.parseDouble(line.replace(DELTAX, "").trim());
				}
				if(line.startsWith(XFACTOR)) {
					xFactor = Double.parseDouble(line.replace(XFACTOR, "").trim());
				}
				if(line.startsWith(YFACTOR)) {
					yFactor = Double.parseDouble(line.replace(YFACTOR, "").trim());
				}
				if(line.startsWith(XUNITS)) {
					String xUnit = line.replace(XUNITS, "").trim();
					if(!(xUnit.equals("HZ"))) {
						throw new UnsupportedDataTypeException("Unsupported X unit: " + xUnit);
					}
				}
				if(line.startsWith(YUNITS)) {
					String yUnit = line.replace(YUNITS, "").trim();
					if(!(yUnit.equals("ARBITRARY UNITS"))) {
						throw new UnsupportedDataTypeException("Unsupported Y unit: " + yUnit);
					}
				}
				if(line.startsWith(XYDATA)) {
					if(!line.contains("(X++(Y..Y))")) {
						throw new UnsupportedDataTypeException("Unknown line compression type: " + line);
					}
					if(deltaX == 0) {
						deltaX = nPoints > 1 ? (lastX - firstX) / (nPoints - 1) : (firstX > lastX ? -xFactor : xFactor);
					}
					xyData = true;
					continue;
				}
				if(!xyData || line.isBlank()) {
					continue;
				}
				DataLine dataLine = decode(line);
				if(dataLine == null) {
					continue;
				}
				List<Double> values = dataLine.y();
				x = dataLine.x() * xFactor;
				if(previousLine != null && previousLine.endsWithDifference() && !values.isEmpty()) {
					/*
					 * Y value check: the first value repeats the last value of the previous line.
					 */
					List<Double> previousValues = previousLine.y();
					double expected = previousValues.get(previousValues.size() - 1);
					if(values.get(0) != expected) {
						logger.warn("Y value check failed at X=" + dataLine.x() + ": expected " + expected + " but got " + values.get(0));
					}
					values = values.subList(1, values.size());
					x += deltaX;
				}
				for(double y : values) {
					double scaledY = y * yFactor;
					if(measurement.getSignals().isEmpty() && !Precision.equalsWithRelativeTolerance(firstY, scaledY, 0.1)) {
						logger.warn("Expected first Y to be " + firstY + " but calculated " + scaledY);
					}
					measurement.addSignal(new VendorSpectrumSignal(x, scaledY));
					x += deltaX;
				}
				x -= deltaX;
				previousLine = dataLine;
			}
		}
		if(nPoints > 0) {
			int signals = measurement.getSignals().size();
			if(signals != nPoints) {
				logger.warn("Expected " + nPoints + " but got " + signals + " signals instead.");
			}
		}
		if(!Precision.equals(lastX, x, Math.abs(deltaX))) {
			logger.warn("Expected last X to be " + lastX + " but calculated " + x);
		}
		return measurement;
	}

	/**
	 * Decodes one line of ASDF or AFFN data.
	 * The first value is the abscissa, the others are the ordinates.
	 */
	private static DataLine decode(String line) throws UnsupportedDataTypeException {

		Matcher matcher = TOKEN.matcher(line);
		Double x = null;
		List<Double> values = new ArrayList<>();
		Double difference = null;
		while(matcher.find()) {
			String token = matcher.group();
			char character = token.charAt(0);
			if(x == null) {
				x = isSqz(character) ? sqz(token) : Double.parseDouble(token);
			} else if(isSqz(character)) {
				values.add(sqz(token));
				difference = null;
			} else if(isDif(character)) {
				if(values.isEmpty()) {
					throw new UnsupportedDataTypeException("DIF value without a preceding value: " + line);
				}
				difference = value(token, DIF_POSITIVE, DIF_NEGATIVE);
				values.add(values.get(values.size() - 1) + difference);
			} else if(DUP.indexOf(character) > 0) {
				if(values.isEmpty()) {
					throw new UnsupportedDataTypeException("DUP value without a preceding value: " + line);
				}
				int count = (int)Double.parseDouble(DUP.indexOf(character) + token.substring(1));
				for(int i = 1; i < count; i++) {
					double previous = values.get(values.size() - 1);
					values.add(difference == null ? previous : previous + difference);
				}
			} else {
				values.add(Double.parseDouble(token));
				difference = null;
			}
		}
		if(x == null) {
			return null;
		}
		return new DataLine(x, values, difference != null);
	}

	private static boolean isSqz(char character) {

		return SQZ_POSITIVE.indexOf(character) >= 0 || SQZ_NEGATIVE.indexOf(character) > 0;
	}

	private static boolean isDif(char character) {

		return DIF_POSITIVE.indexOf(character) >= 0 || DIF_NEGATIVE.indexOf(character) > 0;
	}

	private static double sqz(String token) {

		return value(token, SQZ_POSITIVE, SQZ_NEGATIVE);
	}

	private static double value(String token, String positive, String negative) {

		char character = token.charAt(0);
		int digit = positive.indexOf(character);
		if(digit >= 0) {
			return Double.parseDouble(digit + token.substring(1));
		}
		return -Double.parseDouble(negative.indexOf(character) + token.substring(1));
	}
}
