/*******************************************************************************
 * Copyright (c) 2024, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.msd.converter.supplier.cml.converter.io;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.apache.commons.lang3.StringUtils;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.model.core.IMassSpectrumPeak;
import org.eclipse.chemclipse.model.core.MassSpectrumPeak;
import org.eclipse.chemclipse.model.identifier.ComparisonResult;
import org.eclipse.chemclipse.model.identifier.ILibraryInformation;
import org.eclipse.chemclipse.model.identifier.LibraryInformation;
import org.eclipse.chemclipse.model.implementation.IdentificationTarget;
import org.eclipse.chemclipse.msd.converter.io.AbstractMassSpectraReader;
import org.eclipse.chemclipse.msd.converter.supplier.cml.model.IVendorLibraryMassSpectrum;
import org.eclipse.chemclipse.msd.converter.supplier.cml.model.VendorIon;
import org.eclipse.chemclipse.msd.converter.supplier.cml.model.VendorLibraryMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.MassSpectrumType;
import org.eclipse.chemclipse.msd.model.implementation.MassSpectra;
import org.eclipse.chemclipse.msd.model.implementation.StandaloneMassSpectrum;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.io.RootElement;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Array;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Formula;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Metadata;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.MetadataList;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Molecule;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Name;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Peak;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.PeakList;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Sample;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Spectrum;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.SpectrumData;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.SpectrumType;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Xaxis;
import org.eclipse.chemclipse.xxd.converter.supplier.cml.model.v3.Yaxis;
import org.eclipse.core.runtime.IProgressMonitor;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBException;

public class MassSpectraReader extends AbstractMassSpectraReader {

	private static final Logger logger = Logger.getLogger(MassSpectraReader.class);

	private final boolean library;

	public MassSpectraReader() {

		this(false);
	}

	/**
	 * @param library
	 *            true to read library mass spectra for a database, false for standalone mass spectra
	 */
	public MassSpectraReader(boolean library) {

		this.library = library;
	}

	@Override
	public IMassSpectra read(File file, IProgressMonitor monitor) throws IOException {

		IMassSpectra massSpectra = new MassSpectra();
		try {
			Spectrum spectrum = RootElement.getSpectrum(file);
			if(spectrum.getType() == SpectrumType.MASS_SPECTRUM) {
				if(library) {
					massSpectra.addMassSpectrum(readLibraryMassSpectrum(spectrum));
				} else {
					massSpectra.addMassSpectrum(readStandaloneMassSpectrum(spectrum, file));
				}
			}
		} catch(SAXException | IOException | JAXBException
				| ParserConfigurationException e) {
			logger.warn(e);
		}
		return massSpectra;
	}

	private IStandaloneMassSpectrum readStandaloneMassSpectrum(Spectrum spectrum, File file) {

		IStandaloneMassSpectrum massSpectrum = new StandaloneMassSpectrum();
		massSpectrum.setFile(file);
		massSpectrum.setIdentifier(spectrum.getId());
		readIons(spectrum, massSpectrum);
		PeakList peakList = spectrum.getPeakList();
		if(peakList != null) {
			massSpectrum.setMassSpectrumType(MassSpectrumType.PROFILE);
			readPeaks(peakList, massSpectrum);
		}
		return massSpectrum;
	}

	private IVendorLibraryMassSpectrum readLibraryMassSpectrum(Spectrum spectrum) {

		IVendorLibraryMassSpectrum massSpectrum = new VendorLibraryMassSpectrum();
		massSpectrum.setIdentifier(spectrum.getId());
		readIons(spectrum, massSpectrum);
		MetadataList metadataList = spectrum.getMetadataList();
		if(metadataList != null) {
			for(Metadata metadata : metadataList.getMetadata()) {
				if(metadata.getName().equals("dc:origin")) {
					massSpectrum.getLibraryInformation().setContributor(metadata.getValue());
				}
			}
		}
		Sample sample = spectrum.getSample();
		if(sample != null) {
			readSample(sample, massSpectrum);
		}
		return massSpectrum;
	}

	private void readIons(Spectrum spectrum, IScanMSD scanMSD) {

		SpectrumData spectrumData = spectrum.getSpectrumData();
		List<Double> mzs = new ArrayList<>();
		List<Double> abundances = new ArrayList<>();
		if(spectrumData != null) {
			Xaxis xAxis = spectrumData.getXaxis();
			if(xAxis != null) {
				Array array = xAxis.getArray();
				if(!(array.getUnits().equals("unit:mz"))) {
					logger.warn("Unexpected mass-to-charge unit " + array.getUnits());
				}
				if(array != null) {
					mzs = Arrays.stream( //
							StringUtils.split(array.getValue())) //
							.map(Double::parseDouble) //
							.toList(); //
				}
			}
			Yaxis yAxis = spectrumData.getYaxis();
			if(yAxis != null) {
				Array array = yAxis.getArray();
				if(array != null) {
					if(!(array.getUnits().equals("cmls:relativeAbundance"))) {
						logger.warn("Unexpected abundance unit " + array.getUnits());
					}
					abundances = Arrays.stream( //
							StringUtils.split(array.getValue())) //
							.map(Double::parseDouble)//
							.toList();
				}
			}
			try {
				int scans = Math.min(mzs.size(), abundances.size());
				for(int i = 0; i < scans; i++) {
					double mz = mzs.get(i);
					float abundance = abundances.get(i).floatValue();
					if(yAxis != null && yAxis.getMultiplierToData() != null) {
						abundance = abundance * yAxis.getMultiplierToData().floatValue();
					}
					VendorIon ion = new VendorIon(mz, abundance);
					scanMSD.addIon(ion);
				}
			} catch(NumberFormatException e) {
				logger.warn(e);
			}
		}
	}

	private void readPeaks(PeakList peakList, IStandaloneMassSpectrum massSpectrum) {

		for(Peak peak : peakList.getPeak()) {
			IMassSpectrumPeak massSpectrumPeak = new MassSpectrumPeak();
			if(peak.getXValue() != null) {
				massSpectrumPeak.setIon(peak.getXValue());
			}
			if(peak.getYValue() != null) {
				massSpectrumPeak.setAbundance(peak.getYValue());
			}
			if(peak.getTitle() != null) {
				ILibraryInformation libraryInformation = new LibraryInformation();
				libraryInformation.setName(peak.getTitle());
				ComparisonResult comparisionResult = new ComparisonResult(1f, 1f, 1f, 1f);
				IdentificationTarget identificationTarget = new IdentificationTarget(libraryInformation, comparisionResult);
				identificationTarget.setIdentifier("CML import");
				massSpectrumPeak.getTargets().add(identificationTarget);
			}
			massSpectrum.getPeaks().add(massSpectrumPeak);
		}
	}

	private void readSample(Sample sample, IVendorLibraryMassSpectrum massSpectrum) {

		List<Molecule> molecules = sample.getMolecule();
		if(molecules != null) {
			for(Molecule molecule : molecules) {
				Formula formula = molecule.getFormula();
				if(formula.getConcise() != null) {
					massSpectrum.getLibraryInformation().setFormula(formula.getConcise());
				}
				if(formula.getInline() != null) {
					massSpectrum.getLibraryInformation().setFormula(formula.getInline());
				}
				Name name = molecule.getName();
				if(name != null) {
					if(name.getConvention().equals("cas:regno")) {
						massSpectrum.getLibraryInformation().addCasNumber(name.getValue());
					}
				}
			}
		}
	}
}
