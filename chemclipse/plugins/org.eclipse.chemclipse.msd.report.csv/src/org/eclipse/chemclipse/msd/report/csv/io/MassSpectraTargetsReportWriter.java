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
package org.eclipse.chemclipse.msd.report.csv.io;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.eclipse.chemclipse.model.identifier.ComparisonMetricsClassic;
import org.eclipse.chemclipse.model.identifier.IComparisonMetric;
import org.eclipse.chemclipse.model.identifier.IComparisonResult;
import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;
import org.eclipse.chemclipse.support.text.ValueFormat;

/**
 * Writes one row per identification target. The columns of the comparison
 * metrics depend on the identification algorithms that created the targets,
 * hence they are collected from all targets before the header is written.
 */
public class MassSpectraTargetsReportWriter {

	private static final String[] COLUMNS_LEADING = { //
			"Mass Spectrum Name", //
			"Identification Target" //
	};

	private static final String[] COLUMNS_TRAILING = { //
			"CAS", //
			"Formula", //
			"SMILES", //
			"InChI", //
			"InChIKey", //
			"Identifier", //
			"Database", //
			"Contributor", //
			"Reference ID", //
			"Comments", //
			"Miscellaneous" //
	};

	private final Map<String, DecimalFormat> decimalFormats = new HashMap<>();

	public void generate(File file, boolean append, IMassSpectra massSpectra) throws IOException {

		List<IComparisonMetric> metrics = collectMetrics(massSpectra);
		/*
		 * The header is skipped if the rows are appended to an existing report.
		 */
		boolean printHeader = !append || !file.exists() || file.length() == 0;
		CSVFormat csvFormat = CSVFormat.RFC4180.builder().get();

		try (CSVPrinter csvPrinter = new CSVPrinter(new FileWriter(file, StandardCharsets.UTF_8, append), csvFormat)) {
			if(printHeader) {
				csvPrinter.printRecord(getHeader(metrics));
			}
			for(IScanMSD massSpectrum : massSpectra.getList()) {
				printTargets(csvPrinter, massSpectrum, metrics);
			}
		}
	}

	private List<IComparisonMetric> collectMetrics(IMassSpectra massSpectra) {

		Map<String, IComparisonMetric> collected = new LinkedHashMap<>();
		for(IScanMSD massSpectrum : massSpectra.getList()) {
			for(IIdentificationTarget identificationTarget : massSpectrum.getTargets()) {
				IComparisonResult comparisonResult = identificationTarget.getComparisonResult();
				if(comparisonResult != null) {
					for(IComparisonMetric metric : comparisonResult.getMetrics()) {
						collected.putIfAbsent(metric.getId(), metric);
					}
				}
			}
		}

		if(collected.isEmpty()) {
			return ComparisonMetricsClassic.getMetrics();
		}

		return new ArrayList<>(collected.values());
	}

	private List<String> getHeader(List<IComparisonMetric> metrics) {

		List<String> header = new ArrayList<>(List.of(COLUMNS_LEADING));
		for(IComparisonMetric metric : metrics) {
			String label = metric.getLabel();
			/*
			 * Different algorithms may use the same label for different metrics.
			 */
			header.add(header.contains(label) ? label + " (" + metric.getId() + ")" : label);
		}
		header.addAll(List.of(COLUMNS_TRAILING));

		return header;
	}

	private void printTargets(CSVPrinter csvPrinter, IScanMSD massSpectrum, List<IComparisonMetric> metrics) throws IOException {

		String massSpectrumName = getMassSpectrumName(massSpectrum);
		List<IIdentificationTarget> identificationTargets = IIdentificationTarget.getTargetsSorted(massSpectrum.getTargets(), massSpectrum.getRetentionIndex());
		for(IIdentificationTarget identificationTarget : identificationTargets) {

			ILibraryInformation libraryInformation = identificationTarget.getLibraryInformation();
			if(libraryInformation == null) {
				continue;
			}

			List<Object> record = new ArrayList<>();
			record.add(massSpectrumName);
			record.add(libraryInformation.getName());
			IComparisonResult comparisonResult = identificationTarget.getComparisonResult();
			for(IComparisonMetric metric : metrics) {
				record.add(getMetricValue(comparisonResult, metric));
			}
			record.add(libraryInformation.getCasNumber());
			record.add(libraryInformation.getFormula());
			record.add(libraryInformation.getSmiles());
			record.add(libraryInformation.getInChI());
			record.add(libraryInformation.getInChIKey());
			record.add(identificationTarget.getIdentifier());
			record.add(libraryInformation.getDatabase());
			record.add(libraryInformation.getContributor());
			record.add(libraryInformation.getReferenceIdentifier());
			record.add(libraryInformation.getComments());
			record.add(libraryInformation.getMiscellaneous());
			csvPrinter.printRecord(record);
		}
	}

	private String getMetricValue(IComparisonResult comparisonResult, IComparisonMetric metric) {

		if(comparisonResult == null) {
			return "";
		}

		OptionalDouble value = comparisonResult.getMetric(metric.getId());
		if(value.isEmpty()) {
			return "";
		}

		DecimalFormat decimalFormat = decimalFormats.computeIfAbsent(metric.getFormat(), ValueFormat::getDecimalFormatEnglish);
		return decimalFormat.format(value.getAsDouble());
	}

	private String getMassSpectrumName(IScanMSD massSpectrum) {

		if(massSpectrum instanceof IStandaloneMassSpectrum standaloneMassSpectrum) {
			String name = standaloneMassSpectrum.getName();
			if(name != null && !name.isEmpty()) {
				return name;
			}
			String sampleName = standaloneMassSpectrum.getSampleName();
			if(sampleName != null && !sampleName.isEmpty()) {
				return sampleName;
			}
			File file = standaloneMassSpectrum.getFile();
			if(file != null) {
				return file.getName();
			}
		}

		String identifier = massSpectrum.getIdentifier();
		if(identifier != null && !identifier.isEmpty()) {
			return identifier;
		}

		return "Scan " + massSpectrum.getScanNumber();
	}
}
