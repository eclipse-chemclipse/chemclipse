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
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorFIDMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorFIDSignal;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorSpectrumMeasurement;
import org.eclipse.chemclipse.nmr.converter.supplier.jcampdx.model.VendorSpectrumSignal;
import org.eclipse.chemclipse.xxd.converter.supplier.jcampdx.io.XYDataDecoder;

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
	private static final String OBSERVE_FREQUENCY = "##.OBSERVE FREQUENCY=";
	/*
	 * NTUPLES (JCAMP-DX 5.x), one column per symbol, e.g. a complex spectrum
	 * with the real and the imaginary part on separate pages:
	 * ##SYMBOL= X, R, I, N
	 * ##PAGE= N=1
	 * ##DATA TABLE=(X++(R..R)), XYDATA
	 * ##PAGE= N=2
	 * ##DATA TABLE=(X++(I..I)), XYDATA
	 */
	private static final String SYMBOL = "##SYMBOL=";
	private static final String UNITS = "##UNITS=";
	private static final String FIRST = "##FIRST=";
	private static final String LAST = "##LAST=";
	private static final String FACTOR = "##FACTOR=";
	private static final String VAR_DIM = "##VAR_DIM=";
	private static final String DATA_TABLE = "##DATA TABLE=";
	private static final Pattern DATA_TABLE_XYDATA = Pattern.compile("\\(X\\+\\+\\((\\w)\\.\\.\\1\\)\\)\\s*,\\s*XYDATA");
	private static final String SYMBOL_X = "X";
	private static final String SYMBOL_REAL = "R";
	private static final String SYMBOL_IMAGINARY = "I";

	private static final String HZ = "HZ";
	private static final String SECONDS = "SECONDS";
	private static final String ARBITRARY_UNITS = "ARBITRARY UNITS";

	private record Point(double x, double y) {
	}

	/**
	 * One (X++(Y..Y)) table with the header values it is checked against.
	 */
	private static final class DataTable {

		private final XYDataDecoder decoder;
		private final double deltaX;
		private final double firstY;
		private final double lastX;
		private final int nPoints;
		private final List<Point> points = new ArrayList<>();

		private DataTable(double xFactor, double yFactor, double deltaX, double firstY, double lastX, int nPoints) {

			this.decoder = new XYDataDecoder(xFactor, yFactor, deltaX);
			this.deltaX = deltaX;
			this.firstY = firstY;
			this.lastX = lastX;
			this.nPoints = nPoints;
		}

		private void decode(String line) throws UnsupportedDataTypeException {

			decoder.decode(line, (x, y) -> {
				if(points.isEmpty() && !Precision.equalsWithRelativeTolerance(firstY, y, 0.1)) {
					logger.warn("Expected first Y to be " + firstY + " but calculated " + y);
				}
				points.add(new Point(x, y));
			});
		}

		private void validate() {

			if(nPoints > 0 && points.size() != nPoints) {
				logger.warn("Expected " + nPoints + " but got " + points.size() + " signals instead.");
			}
			if(!Precision.equals(lastX, decoder.getLastX(), Math.abs(deltaX))) {
				logger.warn("Expected last X to be " + lastX + " but calculated " + decoder.getLastX());
			}
		}
	}

	public IComplexSignalMeasurement<?> read(File file) throws IOException {

		double firstX = 0;
		double firstY = 0;
		double lastX = 0;
		double deltaX = 0;
		double xFactor = 1;
		double yFactor = 1;
		int nPoints = 0;
		double observeFrequency = 0;
		boolean timeDomain = false;

		String[] symbols = new String[0];
		String[] units = new String[0];
		String[] first = new String[0];
		String[] last = new String[0];
		String[] factor = new String[0];
		String[] varDim = new String[0];

		DataTable real = null;
		DataTable imaginary = null;
		DataTable table = null;

		try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {
			String line;
			while((line = bufferedReader.readLine()) != null) {
				if(line.contains(COMMENT_MARKER)) {
					line = line.substring(0, line.indexOf(COMMENT_MARKER));
				}
				/*
				 * Some writers (e.g. ISAS) indent every line, the labels included.
				 */
				line = line.strip();
				if(line.startsWith(HEADER_MARKER)) {
					table = null;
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
				if(line.startsWith(OBSERVE_FREQUENCY)) {
					/*
					 * Can be left empty, e.g. "##.OBSERVE FREQUENCY= $$ unknown"
					 */
					String value = line.replace(OBSERVE_FREQUENCY, "").trim();
					if(!value.isEmpty()) {
						observeFrequency = Double.parseDouble(value);
					}
				}
				if(line.startsWith(XUNITS)) {
					timeDomain = isTimeDomain(line.replace(XUNITS, "").trim());
				}
				if(line.startsWith(YUNITS)) {
					checkYUnit(line.replace(YUNITS, "").trim());
				}
				if(line.startsWith(SYMBOL)) {
					symbols = columns(line, SYMBOL);
				}
				if(line.startsWith(UNITS)) {
					units = columns(line, UNITS);
				}
				if(line.startsWith(FIRST)) {
					first = columns(line, FIRST);
				}
				if(line.startsWith(LAST)) {
					last = columns(line, LAST);
				}
				if(line.startsWith(FACTOR)) {
					factor = columns(line, FACTOR);
				}
				if(line.startsWith(VAR_DIM)) {
					varDim = columns(line, VAR_DIM);
				}
				if(line.startsWith(XYDATA)) {
					if(!line.contains("(X++(Y..Y))")) {
						throw new UnsupportedDataTypeException("Unknown line compression type: " + line);
					}
					if(deltaX == 0) {
						deltaX = nPoints > 1 ? (lastX - firstX) / (nPoints - 1) : (firstX > lastX ? -xFactor : xFactor);
					}
					table = new DataTable(xFactor, yFactor, deltaX, firstY, lastX, nPoints);
					real = table;
					continue;
				}
				if(line.startsWith(DATA_TABLE)) {
					Matcher matcher = DATA_TABLE_XYDATA.matcher(line);
					if(!matcher.find()) {
						throw new UnsupportedDataTypeException("Unknown data table: " + line);
					}
					String symbol = matcher.group(1);
					int xColumn = column(symbols, SYMBOL_X);
					int yColumn = column(symbols, symbol);
					String xUnit = value(units, xColumn);
					if(!xUnit.isEmpty()) {
						timeDomain = isTimeDomain(xUnit);
					}
					String yUnit = value(units, yColumn);
					if(!yUnit.isEmpty()) {
						checkYUnit(yUnit);
					}
					double pageFirstX = number(first, xColumn, 0);
					double pageLastX = number(last, xColumn, 0);
					double pageXFactor = number(factor, xColumn, 1);
					int pagePoints = (int)number(varDim, yColumn, 0);
					double pageDeltaX = pagePoints > 1 ? (pageLastX - pageFirstX) / (pagePoints - 1) : (pageFirstX > pageLastX ? -pageXFactor : pageXFactor);
					table = new DataTable(pageXFactor, number(factor, yColumn, 1), pageDeltaX, number(first, yColumn, 0), pageLastX, pagePoints);
					if(symbol.equals(SYMBOL_REAL)) {
						real = table;
					} else if(symbol.equals(SYMBOL_IMAGINARY)) {
						imaginary = table;
					} else {
						throw new UnsupportedDataTypeException("Unsupported data table symbol: " + symbol);
					}
					continue;
				}
				if(table == null || line.isBlank()) {
					continue;
				}
				table.decode(line);
			}
		}
		if(real == null) {
			return new VendorSpectrumMeasurement();
		}
		real.validate();
		if(imaginary != null) {
			imaginary.validate();
			if(imaginary.points.size() != real.points.size()) {
				logger.warn("Got " + real.points.size() + " real but " + imaginary.points.size() + " imaginary points.");
			}
		}
		if(timeDomain) {
			if(observeFrequency == 0) {
				logger.warn("Missing " + OBSERVE_FREQUENCY + " of the FID.");
			}
			/*
			 * The spectral width is the reciprocal of the dwell time.
			 */
			VendorFIDMeasurement measurement = new VendorFIDMeasurement(1 / Math.abs(real.deltaX), observeFrequency);
			for(int i = 0; i < real.points.size(); i++) {
				Point point = real.points.get(i);
				measurement.addSignal(new VendorFIDSignal(point.x(), point.y(), imaginaryY(imaginary, i)));
			}
			return measurement;
		}
		VendorSpectrumMeasurement measurement = new VendorSpectrumMeasurement();
		for(int i = 0; i < real.points.size(); i++) {
			Point point = real.points.get(i);
			measurement.addSignal(new VendorSpectrumSignal(point.x(), point.y(), imaginaryY(imaginary, i)));
		}
		return measurement;
	}

	private static double imaginaryY(DataTable imaginary, int index) {

		return imaginary != null && index < imaginary.points.size() ? imaginary.points.get(index).y() : 0;
	}

	/**
	 * A spectrum is given in Hz, a free induction decay in seconds.
	 */
	private static boolean isTimeDomain(String xUnit) throws UnsupportedDataTypeException {

		return switch(xUnit) {
			case HZ -> false;
			case SECONDS -> true;
			default -> throw new UnsupportedDataTypeException("Unsupported X unit: " + xUnit);
		};
	}

	private static void checkYUnit(String yUnit) throws UnsupportedDataTypeException {

		if(!yUnit.equals(ARBITRARY_UNITS)) {
			throw new UnsupportedDataTypeException("Unsupported Y unit: " + yUnit);
		}
	}

	/**
	 * Splits a comma separated NTUPLES header line into its columns.
	 */
	private static String[] columns(String line, String marker) {

		String[] columns = line.substring(marker.length()).split(",", -1);
		for(int i = 0; i < columns.length; i++) {
			columns[i] = columns[i].trim();
		}
		return columns;
	}

	private static int column(String[] symbols, String symbol) throws UnsupportedDataTypeException {

		for(int i = 0; i < symbols.length; i++) {
			if(symbols[i].equals(symbol)) {
				return i;
			}
		}
		throw new UnsupportedDataTypeException("Missing symbol " + symbol + " in " + SYMBOL);
	}

	private static String value(String[] columns, int column) {

		return column < columns.length ? columns[column] : "";
	}

	private static double number(String[] columns, int column, double defaultValue) {

		String value = value(columns, column);
		return value.isEmpty() ? defaultValue : Double.parseDouble(value);
	}
}
