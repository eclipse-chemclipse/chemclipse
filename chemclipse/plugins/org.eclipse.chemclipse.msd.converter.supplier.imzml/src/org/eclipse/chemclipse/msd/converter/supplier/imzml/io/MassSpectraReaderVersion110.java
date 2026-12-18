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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.io;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.msd.converter.io.AbstractMassSpectraReader;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ExternalArray;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ExternalDataType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.IImagingMassSpectrum;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.ImagingMassSpectrum;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.BinaryDataArrayListType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.BinaryDataArrayType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.CVParamType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.DataProcessingListType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.DataProcessingType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.FileDescriptionType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.InstrumentConfigurationType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.MzMLType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ProcessingMethodType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.RunType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ScanListType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.SoftwareType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.SpectrumListType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.SpectrumType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.UserParamType;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.MassSpectrumType;
import org.eclipse.chemclipse.msd.model.core.Polarity;
import org.eclipse.chemclipse.msd.model.implementation.MassSpectra;
import org.eclipse.chemclipse.support.history.EditInformation;
import org.eclipse.chemclipse.support.history.IEditInformation;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.SubMonitor;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBException;

/**
 * Reads imzML 1.1.0 files. The metadata is stored in an mzML-like XML file
 * while the m/z and intensity arrays are stored in a separate binary .ibd file.
 */
public class MassSpectraReaderVersion110 extends AbstractMassSpectraReader {

	private static final Logger logger = Logger.getLogger(MassSpectraReaderVersion110.class);

	@Override
	public IMassSpectra read(File file, IProgressMonitor monitor) throws IOException {

		File binaryDataFile = ExternalBinaryReader.getBinaryDataFile(file);
		if(binaryDataFile == null) {
			throw new FileNotFoundException("The binary data file (" + ExternalBinaryReader.FILE_EXTENSION + ") of " + file.getAbsolutePath() + " is missing.");
		}

		MzMLType mzML;
		try {
			mzML = XmlReader110.getMzML(file);
		} catch(SAXException | JAXBException | ParserConfigurationException e) {
			throw new IOException("Failed to parse " + file.getName() + ".", e);
		}

		IMassSpectra massSpectra = new MassSpectra();
		massSpectra.setName(file.getName());

		RunType run = mzML.getRun();
		SpectrumListType spectrumList = run != null ? run.getSpectrumList() : null;
		if(spectrumList == null) {
			return massSpectra;
		}

		String instrument = getInstrument(run);
		Date date = run.getStartTimeStamp() != null ? run.getStartTimeStamp().toGregorianCalendar().getTime() : null;
		List<IEditInformation> editHistory = getEditHistory(mzML);

		List<SpectrumType> spectra = spectrumList.getSpectrum();
		SubMonitor subMonitor = SubMonitor.convert(monitor, "Read imzML mass spectra", spectra.size());
		try (ExternalBinaryReader binaryReader = new ExternalBinaryReader(binaryDataFile)) {
			validateUUID(mzML, binaryReader);
			for(SpectrumType spectrum : spectra) {
				IImagingMassSpectrum massSpectrum = readMassSpectrum(spectrum, binaryReader);
				if(massSpectrum != null) {
					massSpectrum.setFile(file);
					massSpectrum.setIdentifier(file.getName());
					massSpectrum.setSampleName(mzML.getId());
					massSpectrum.setInstrument(instrument);
					massSpectrum.setDate(date);
					massSpectrum.getEditHistory().addAll(editHistory);
					massSpectra.addMassSpectrum(massSpectrum);
				}
				subMonitor.worked(1);
			}
		}
		return massSpectra;
	}

	private IImagingMassSpectrum readMassSpectrum(SpectrumType spectrum, ExternalBinaryReader binaryReader) throws IOException {

		ExternalArray mzArray = null;
		ExternalArray intensityArray = null;
		BinaryDataArrayListType binaryDataArrayList = spectrum.getBinaryDataArrayList();
		if(binaryDataArrayList != null) {
			for(BinaryDataArrayType binaryDataArray : binaryDataArrayList.getBinaryDataArray()) {
				List<CVParamType> cvParams = XmlReader110.getCvParams(binaryDataArray);
				if(XmlReader110.hasCvParam(cvParams, XmlReader110.MZ_ARRAY)) {
					mzArray = getExternalArray(cvParams, spectrum);
				} else if(XmlReader110.hasCvParam(cvParams, XmlReader110.INTENSITY_ARRAY)) {
					intensityArray = getExternalArray(cvParams, spectrum);
				}
			}
		}
		if(mzArray == null || intensityArray == null) {
			logger.warn("Skipped spectrum " + spectrum.getId() + " without external m/z and intensity array.");
			return null;
		}

		ImagingMassSpectrum massSpectrum = new ImagingMassSpectrum(binaryReader.getFile(), mzArray, intensityArray);
		massSpectrum.setDescription(spectrum.getId());
		massSpectrum.setMassSpectrometer((short)1);

		List<CVParamType> cvParams = XmlReader110.getCvParams(spectrum);
		for(CVParamType cvParam : cvParams) {
			String accession = cvParam.getAccession();
			if("MS:1000127".equals(accession)) {
				massSpectrum.setMassSpectrumType(MassSpectrumType.CENTROID);
			} else if("MS:1000128".equals(accession)) {
				massSpectrum.setMassSpectrumType(MassSpectrumType.PROFILE);
			} else if("MS:1000129".equals(accession)) {
				massSpectrum.setPolarity(Polarity.NEGATIVE);
			} else if("MS:1000130".equals(accession)) {
				massSpectrum.setPolarity(Polarity.POSITIVE);
			} else if("MS:1000511".equals(accession)) {
				massSpectrum.setMassSpectrometer((short)XmlReader110.getLong(cvParams, accession, 1));
			}
		}

		ScanListType scanList = spectrum.getScanList();
		if(scanList != null) {
			List<CVParamType> scanParams = XmlReader110.getCvParams(scanList.getScan());
			int x = (int)XmlReader110.getLong(scanParams, XmlReader110.POSITION_X, 0);
			int y = (int)XmlReader110.getLong(scanParams, XmlReader110.POSITION_Y, 0);
			int z = (int)XmlReader110.getLong(scanParams, XmlReader110.POSITION_Z, 0);
			massSpectrum.setPixel(x, y, z);
		}

		/*
		 * The total signal is shown without loading all ions.
		 * It is summed up the same way as the loaded scan does, so it doesn't change on load.
		 * The total ion current (MS:1000285) is not used, as some writers store the integral.
		 */
		float totalSignal = 0;
		for(double intensity : binaryReader.readArray(intensityArray)) {
			totalSignal += (float)intensity;
		}
		massSpectrum.setTotalSignal(totalSignal);
		return massSpectrum;
	}

	private ExternalArray getExternalArray(List<CVParamType> cvParams, SpectrumType spectrum) throws IOException {

		long offset = XmlReader110.getLong(cvParams, XmlReader110.EXTERNAL_OFFSET, -1);
		if(offset < 0) {
			throw new IOException("Spectrum " + spectrum.getId() + " has no external offset.");
		}
		int arrayLength = (int)XmlReader110.getLong(cvParams, XmlReader110.EXTERNAL_ARRAY_LENGTH, spectrum.getDefaultArrayLength());
		long encodedLength = XmlReader110.getLong(cvParams, XmlReader110.EXTERNAL_ENCODED_LENGTH, 0);

		ExternalDataType dataType = null;
		boolean zlibCompressed = false;
		for(CVParamType cvParam : cvParams) {
			String accession = cvParam.getAccession();
			ExternalDataType type = ExternalDataType.fromAccession(accession);
			if(type != null) {
				dataType = type;
			} else if(XmlReader110.ZLIB_COMPRESSION.equals(accession)) {
				zlibCompressed = true;
			} else if(!XmlReader110.NO_COMPRESSION.equals(accession) && cvParam.getName() != null && cvParam.getName().contains("compression")) {
				throw new IOException("The compression " + cvParam.getName() + " is not supported.");
			}
		}
		if(dataType == null) {
			throw new IOException("Spectrum " + spectrum.getId() + " has no supported binary data type.");
		}
		return new ExternalArray(offset, arrayLength, encodedLength, dataType, zlibCompressed);
	}

	private void validateUUID(MzMLType mzML, ExternalBinaryReader binaryReader) throws IOException {

		FileDescriptionType fileDescription = mzML.getFileDescription();
		if(fileDescription == null) {
			return;
		}
		List<CVParamType> fileContent = XmlReader110.getCvParams(fileDescription.getFileContent());
		String expected = ExternalBinaryReader.normalizeUUID(XmlReader110.getValue(fileContent, XmlReader110.UNIVERSALLY_UNIQUE_IDENTIFIER));
		if(expected.isEmpty()) {
			return;
		}
		String actual = binaryReader.readUUID();
		if(!expected.equals(actual)) {
			logger.warn("The UUID " + actual + " of " + binaryReader.getFile().getName() + " does not match the imzML UUID " + expected + ".");
		}
	}

	private String getInstrument(RunType run) {

		if(run.getDefaultInstrumentConfigurationRef() instanceof InstrumentConfigurationType instrumentConfiguration) {
			List<CVParamType> cvParams = XmlReader110.getCvParams(instrumentConfiguration);
			if(!cvParams.isEmpty()) {
				return cvParams.get(0).getName();
			}
			return instrumentConfiguration.getId();
		}
		return null;
	}

	private List<IEditInformation> getEditHistory(MzMLType mzML) {

		List<IEditInformation> editHistory = new ArrayList<>();
		DataProcessingListType dataProcessingList = mzML.getDataProcessingList();
		if(dataProcessingList == null) {
			return editHistory;
		}
		for(DataProcessingType dataProcessing : dataProcessingList.getDataProcessing()) {
			for(ProcessingMethodType processingMethod : dataProcessing.getProcessingMethod()) {
				String editor = processingMethod.getSoftwareRef() instanceof SoftwareType software ? software.getId() : "";
				for(CVParamType cvParam : processingMethod.getCvParam()) {
					editHistory.add(new EditInformation(cvParam.getName(), editor));
				}
				for(UserParamType userParam : processingMethod.getUserParam()) {
					editHistory.add(new EditInformation(userParam.getName(), editor));
				}
			}
		}
		return editHistory;
	}
}
