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

import org.apache.commons.math3.util.Precision;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IComplexSignalMeasurement;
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
		XYDataDecoder decoder = null;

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
					decoder = new XYDataDecoder(xFactor, yFactor, deltaX);
					xyData = true;
					continue;
				}
				if(!xyData || line.isBlank()) {
					continue;
				}
				final double expectedFirstY = firstY;
				decoder.decode(line, (x, y) -> {
					if(measurement.getSignals().isEmpty() && !Precision.equalsWithRelativeTolerance(expectedFirstY, y, 0.1)) {
						logger.warn("Expected first Y to be " + expectedFirstY + " but calculated " + y);
					}
					measurement.addSignal(new VendorSpectrumSignal(x, y));
				});
			}
		}
		if(nPoints > 0) {
			int signals = measurement.getSignals().size();
			if(signals != nPoints) {
				logger.warn("Expected " + nPoints + " but got " + signals + " signals instead.");
			}
		}
		if(decoder != null && !Precision.equals(lastX, decoder.getLastX(), Math.abs(deltaX))) {
			logger.warn("Expected last X to be " + lastX + " but calculated " + decoder.getLastX());
		}
		return measurement;
	}
}
