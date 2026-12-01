/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.xxd.converter.supplier.jcampdx.io;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.chemclipse.logging.core.Logger;

import jakarta.activation.UnsupportedDataTypeException;

/**
 * Decodes the lines of an (X++(Y..Y)) data table in AFFN or ASDF form.
 * The decoder keeps state between lines, so use one instance per table.
 */
public class XYDataDecoder {

	private static final Logger logger = Logger.getLogger(XYDataDecoder.class);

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

	@FunctionalInterface
	public interface PointConsumer {

		void accept(double x, double y);
	}

	private record DataLine(double x, List<Double> y, boolean endsWithDifference) {
	}

	private final double xFactor;
	private final double yFactor;
	private final double deltaX;
	private DataLine previousLine = null;
	private double x = 0;

	/**
	 * @param xFactor
	 *            ##XFACTOR, scales the abscissa of each line
	 * @param yFactor
	 *            ##YFACTOR, scales the ordinates
	 * @param deltaX
	 *            ##DELTAX, the step between two ordinates in X units (not scaled by xFactor)
	 */
	public XYDataDecoder(double xFactor, double yFactor, double deltaX) {

		this.xFactor = xFactor;
		this.yFactor = yFactor;
		this.deltaX = deltaX;
	}

	/**
	 * Decodes one data line and passes each point, already scaled by the factors, to the consumer.
	 * Lines without data are skipped.
	 */
	public void decode(String line, PointConsumer consumer) throws UnsupportedDataTypeException {

		DataLine dataLine = parse(line);
		if(dataLine == null) {
			return;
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
			consumer.accept(x, y * yFactor);
			x += deltaX;
		}
		x -= deltaX;
		previousLine = dataLine;
	}

	/**
	 * @return the X value of the last decoded point
	 */
	public double getLastX() {

		return x;
	}

	/**
	 * Parses one line of ASDF or AFFN data.
	 * The first value is the abscissa, the others are the ordinates.
	 */
	private static DataLine parse(String line) throws UnsupportedDataTypeException {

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
