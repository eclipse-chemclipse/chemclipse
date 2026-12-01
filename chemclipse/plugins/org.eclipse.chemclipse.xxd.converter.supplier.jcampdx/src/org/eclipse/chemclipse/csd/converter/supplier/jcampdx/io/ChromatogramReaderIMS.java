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
package org.eclipse.chemclipse.csd.converter.supplier.jcampdx.io;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.math3.util.Precision;
import org.eclipse.chemclipse.csd.converter.io.AbstractChromatogramCSDReader;
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.model.IVendorChromatogram;
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.model.VendorChromatogram;
import org.eclipse.chemclipse.csd.converter.supplier.jcampdx.model.VendorScan;
import org.eclipse.chemclipse.csd.model.core.IChromatogramCSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IChromatogramOverview;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.model.exceptions.ReferenceMustNotBeNullException;
import org.eclipse.chemclipse.model.identifier.ComparisonResult;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.model.identifier.LibraryInformation;
import org.eclipse.chemclipse.model.implementation.IdentificationTarget;
import org.eclipse.chemclipse.xxd.converter.supplier.jcampdx.io.XYDataDecoder;
import org.eclipse.core.runtime.IProgressMonitor;

import jakarta.activation.UnsupportedDataTypeException;

/**
 * Reads a JCAMP-DX ion mobility spectrum (##DATA TYPE=ION MOBILITY SPECTRUM) as published by ISAS Dortmund
 * into a chromatogram, one scan per point, with the ion current as total signal.
 * Every labelled data record is kept as header data, including the IMS specific ones such as ##.DRIFT GAS.
 */
public class ChromatogramReaderIMS extends AbstractChromatogramCSDReader {

	public static final String CONVERTER_ID = "org.eclipse.chemclipse.csd.converter.supplier.jcampdx.ims";
	static final String ION_MOBILITY_SPECTRUM = "ION MOBILITY SPECTRUM";

	private static final Logger logger = Logger.getLogger(ChromatogramReaderIMS.class);

	private static final String COMMENT_MARKER = "$$";
	private static final String LABEL_MARKER = "##";
	private static final String TITLE = "TITLE";
	private static final String DATA_TYPE = "DATA TYPE";
	private static final String LONG_DATE = "LONG DATE";
	private static final String SPECTROMETER_DATA_SYSTEM = "SPECTROMETER/DATA SYSTEM";
	private static final String XUNITS = "XUNITS";
	private static final String YUNITS = "YUNITS";
	private static final String FIRSTX = "FIRSTX";
	private static final String LASTX = "LASTX";
	private static final String DELTAX = "DELTAX";
	private static final String XFACTOR = "XFACTOR";
	private static final String YFACTOR = "YFACTOR";
	private static final String NPOINTS = "NPOINTS";
	private static final String FIRSTY = "FIRSTY";
	private static final String XYDATA = "XYDATA";
	private static final String END = "END";
	private static final String XY_TABLE = "(X++(Y..Y))";
	private static final String PEAK_ASSIGNMENT = "PEAK ASSIGNMENT";
	private static final String IDENTIFIER = "JCAMP-DX Peak Assignment";
	/*
	 * (X, Y, [W,] <A>) with optional parentheses, the assignment may span several lines.
	 */
	private static final Pattern ASSIGNMENT = Pattern.compile("\\(?\\s*([^,<()]+),\\s*([^,<()]+),(?:\\s*([^,<()]+),)?\\s*<([^>]*)>\\s*\\)?");
	private static final Pattern MOLECULE_FILE = Pattern.compile("load\\s+\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);
	private static final String NO_DATA = "no data";

	private record Point(double x, double y) {
	}

	@Override
	public IChromatogramCSD read(File file, IProgressMonitor monitor) throws IOException {

		Map<String, String> labels = new LinkedHashMap<>();
		List<Point> points = new ArrayList<>();
		XYDataDecoder decoder = null;
		String label = null;
		/*
		 * JCAMP-DX is ASCII, but older files carry Latin-1 characters, e.g. µg/L in ##CONCENTRATIONS.
		 */
		try (BufferedReader bufferedReader = Files.newBufferedReader(file.toPath(), StandardCharsets.ISO_8859_1)) {
			String line;
			while((line = bufferedReader.readLine()) != null) {
				if(line.contains(COMMENT_MARKER)) {
					line = line.substring(0, line.indexOf(COMMENT_MARKER));
				}
				if(line.startsWith(LABEL_MARKER)) {
					int delimiter = line.indexOf('=');
					if(delimiter < 0) {
						continue;
					}
					label = line.substring(LABEL_MARKER.length(), delimiter).trim().toUpperCase(Locale.ROOT);
					String value = line.substring(delimiter + 1).trim();
					if(label.equals(END)) {
						break;
					}
					if(label.equals(XYDATA)) {
						decoder = createDecoder(labels, value);
						continue;
					}
					labels.put(label, value);
				} else if(XYDATA.equals(label)) {
					if(!line.isBlank()) {
						decoder.decode(line, (x, y) -> points.add(new Point(x, y)));
					}
				} else if(label != null && !line.isBlank()) {
					/*
					 * Continuation of a multi-line value, e.g. ##NAMES or ##.REDUCED MOBILITY.
					 */
					String value = labels.get(label);
					labels.put(label, value.isEmpty() ? line.trim() : value + "\n" + line.trim());
				}
			}
		}
		if(decoder == null) {
			throw new UnsupportedDataTypeException("The file contains no " + XYDATA + "=" + XY_TABLE + " table.");
		}
		validate(labels, points, decoder);
		return createChromatogram(file, labels, points);
	}

	@Override
	public IChromatogramOverview readOverview(File file, IProgressMonitor monitor) throws IOException {

		return read(file, monitor);
	}

	private XYDataDecoder createDecoder(Map<String, String> labels, String table) throws UnsupportedDataTypeException {

		String dataType = labels.getOrDefault(DATA_TYPE, "");
		if(!dataType.toUpperCase(Locale.ROOT).contains(ION_MOBILITY_SPECTRUM)) {
			throw new UnsupportedDataTypeException("Unsupported data type: " + dataType);
		}
		if(!table.replace(" ", "").equals(XY_TABLE)) {
			throw new UnsupportedDataTypeException("Unsupported table: " + table);
		}
		return new XYDataDecoder(getNumber(labels, XFACTOR, 1), getNumber(labels, YFACTOR, 1), getDeltaX(labels));
	}

	private double getDeltaX(Map<String, String> labels) {

		double deltaX = getNumber(labels, DELTAX, 0);
		if(deltaX != 0) {
			return deltaX;
		}
		int numberOfPoints = (int)getNumber(labels, NPOINTS, 0);
		if(numberOfPoints > 1) {
			return (getNumber(labels, LASTX, 0) - getNumber(labels, FIRSTX, 0)) / (numberOfPoints - 1);
		}
		return getNumber(labels, XFACTOR, 1);
	}

	private void validate(Map<String, String> labels, List<Point> points, XYDataDecoder decoder) {

		int numberOfPoints = (int)getNumber(labels, NPOINTS, 0);
		if(numberOfPoints > 0 && points.size() != numberOfPoints) {
			logger.warn("Expected " + numberOfPoints + " points but got " + points.size() + " instead.");
		}
		if(labels.containsKey(FIRSTY) && !points.isEmpty()) {
			double firstY = getNumber(labels, FIRSTY, 0);
			if(!Precision.equalsWithRelativeTolerance(firstY, points.get(0).y(), 0.1)) {
				logger.warn("Expected first Y to be " + firstY + " but calculated " + points.get(0).y());
			}
		}
		if(labels.containsKey(LASTX)) {
			double lastX = getNumber(labels, LASTX, 0);
			if(!Precision.equals(lastX, decoder.getLastX(), Math.abs(getDeltaX(labels)))) {
				logger.warn("Expected last X to be " + lastX + " but calculated " + decoder.getLastX());
			}
		}
	}

	private IChromatogramCSD createChromatogram(File file, Map<String, String> labels, List<Point> points) throws UnsupportedDataTypeException {

		IVendorChromatogram chromatogram = new VendorChromatogram();
		chromatogram.putHeaderData(labels);
		chromatogram.setDataName(labels.getOrDefault(TITLE, ""));
		chromatogram.setInstrument(labels.getOrDefault(SPECTROMETER_DATA_SYSTEM, ""));
		if(labels.containsKey(LONG_DATE)) {
			parseDate(labels.get(LONG_DATE), chromatogram);
		}
		chromatogram.setIntensityUnit(getIntensityUnit(labels.getOrDefault(YUNITS, "")));
		/*
		 * TODO The X axis is the drift time, but a chromatogram only knows the retention time, which is incorrect.
		 * The retention time is held in whole milliseconds, too coarse for drift time steps of a few µs,
		 * so the drift time in µs is stored as retention time in ms, i.e. the axis in seconds shows the drift time in ms.
		 */
		double microseconds = getMicroseconds(labels.getOrDefault(XUNITS, ""));
		for(Point point : points) {
			int retentionTime = (int)Math.round(point.x() * microseconds);
			chromatogram.addScan(new VendorScan(retentionTime, (float)point.y()));
		}
		if(labels.containsKey(PEAK_ASSIGNMENT)) {
			addPeakAssignments(chromatogram, labels.get(PEAK_ASSIGNMENT), microseconds);
		}
		/*
		 * ChromatogramSupport.calculateScanIntervalAndDelay rounds to steps of 10 ms, far too coarse here.
		 */
		chromatogram.setScanDelay(chromatogram.getStartRetentionTime());
		chromatogram.setScanInterval((int)Math.round(Math.abs(getDeltaX(labels)) * microseconds));
		chromatogram.setFile(file);
		chromatogram.setConverterId(CONVERTER_ID);
		return chromatogram;
	}

	/**
	 * Adds each ##PEAK ASSIGNMENT as identification target to the strongest scan within the peak width around its drift time.
	 * The scan is chosen by the absolute signal, as some files record the ion current with an inverted sign.
	 * The names are taken as stated: in imsdemo.dx they contradict the ##.REDUCED MOBILITY values,
	 * which place acetone (1.73) before pentane (1.44), while the assignment lists pentane first.
	 */
	private static void addPeakAssignments(IVendorChromatogram chromatogram, String peakAssignment, double microseconds) {

		String table = peakAssignment.replace('\n', ' ');
		if(table.startsWith("(XYWA)") || table.startsWith("(XYA)")) {
			table = table.substring(table.indexOf(')') + 1);
		} else {
			logger.warn("Unsupported peak assignment table: " + peakAssignment);
			return;
		}
		Matcher matcher = ASSIGNMENT.matcher(table);
		while(matcher.find()) {
			String name = getAssignedName(matcher.group(4));
			if(name.isEmpty() || name.equalsIgnoreCase(NO_DATA)) {
				continue;
			}
			try {
				double driftTime = Double.parseDouble(matcher.group(1).replaceAll("\\s", "")) * microseconds;
				double width = matcher.group(3) != null ? Double.parseDouble(matcher.group(3).replaceAll("\\s", "")) * microseconds : 0;
				IScan scan = getStrongestScan(chromatogram, driftTime, width);
				if(scan == null) {
					logger.warn("No scan found for the peak assignment " + name + " at " + matcher.group(1));
					continue;
				}
				ILibraryInformation libraryInformation = new LibraryInformation();
				libraryInformation.setName(name);
				scan.getTargets().add(new IdentificationTarget(libraryInformation, ComparisonResult.COMPARISON_RESULT_BEST_MATCH, IDENTIFIER));
			} catch(NumberFormatException | ReferenceMustNotBeNullException e) {
				logger.warn(e);
			}
		}
	}

	/**
	 * @return the molecule of a CHIME script (load "pentane.mol"; ...) or else the assignment text
	 */
	private static String getAssignedName(String assignment) {

		Matcher matcher = MOLECULE_FILE.matcher(assignment);
		if(matcher.find()) {
			String fileName = matcher.group(1).trim();
			int extension = fileName.lastIndexOf('.');
			return extension > 0 ? fileName.substring(0, extension) : fileName;
		}
		return assignment.trim();
	}

	/**
	 * @return the scan with the largest absolute signal within the window, or the nearest scan for a window of zero width
	 */
	private static IScan getStrongestScan(IVendorChromatogram chromatogram, double driftTime, double width) {

		IScan result = null;
		for(IScan scan : chromatogram.getScans()) {
			double distance = Math.abs(scan.getRetentionTime() - driftTime);
			if(width > 0) {
				if(distance <= width / 2 && (result == null || Math.abs(scan.getTotalSignal()) > Math.abs(result.getTotalSignal()))) {
					result = scan;
				}
			} else if(result == null || distance < Math.abs(result.getRetentionTime() - driftTime)) {
				result = scan;
			}
		}
		return result;
	}

	/**
	 * @return the symbol shown in brackets behind the intensity axis title
	 */
	private static String getIntensityUnit(String yUnit) {

		return switch(yUnit.toUpperCase(Locale.ROOT)) {
			case "PICOAMPERES" -> "pA";
			case "NANOAMPERES" -> "nA";
			case "VOLTS" -> "V";
			case "MILLIVOLTS" -> "mV";
			case "ARBITRARY UNITS", "ARBITRARY" -> "";
			default -> yUnit;
		};
	}

	/**
	 * @return the number of microseconds in one X unit
	 */
	private static double getMicroseconds(String xUnit) throws UnsupportedDataTypeException {

		return switch(xUnit.toUpperCase(Locale.ROOT)) {
			case "SECONDS" -> 1E6;
			case "MILLISECONDS" -> 1E3;
			case "MICROSECONDS" -> 1;
			default -> throw new UnsupportedDataTypeException("Unsupported X unit: " + xUnit);
		};
	}

	private static void parseDate(String longDate, IVendorChromatogram chromatogram) {

		/*
		 * ##LONG DATE=YYYY/MM/DD [HH:MM:SS[.SSSS] [±UUUU]]
		 */
		String date = longDate.replaceAll("(:\\d\\d)\\.\\d+", "$1");
		for(String pattern : new String[]{"yyyy/MM/dd HH:mm:ss Z", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd"}) {
			try {
				chromatogram.setDate(new SimpleDateFormat(pattern, Locale.ROOT).parse(date));
				return;
			} catch(ParseException e) {
				// try the next pattern
			}
		}
		logger.warn("Failed to parse the date: " + longDate);
	}

	/**
	 * Some writers put blanks into numbers, e.g. ##FIRSTY=0. 4491087E+01, so they are removed before parsing.
	 */
	private static double getNumber(Map<String, String> labels, String label, double defaultValue) {

		String value = labels.get(label);
		if(value == null) {
			return defaultValue;
		}
		try {
			return Double.parseDouble(value.replaceAll("\\s", ""));
		} catch(NumberFormatException e) {
			logger.warn("Failed to parse ##" + label + "=" + value);
			return defaultValue;
		}
	}
}
