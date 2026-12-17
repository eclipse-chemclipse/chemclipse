/*******************************************************************************
 * Copyright (c) 2015, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - adapted for MALDI
 *******************************************************************************/
package org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.io;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.eclipse.chemclipse.converter.l10n.ConverterMessages;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.msd.converter.io.AbstractMassSpectraReader;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.DataProcessing;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.Maldi;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.MsRun;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.ObjectFactory;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.Peaks;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.Scan;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.internal.v22.model.Software;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.model.IVendorMassSpectra;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.model.VendorIon;
import org.eclipse.chemclipse.msd.converter.supplier.mzxml.model.VendorMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.core.IRegularMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.MassSpectrumType;
import org.eclipse.chemclipse.msd.model.core.Polarity;
import org.eclipse.chemclipse.msd.model.implementation.RegularLibraryMassSpectrum;
import org.eclipse.chemclipse.msd.model.implementation.StandaloneMassSpectrum;
import org.eclipse.chemclipse.support.history.EditInformation;
import org.eclipse.chemclipse.support.xml.XmlParserFactory;
import org.eclipse.core.runtime.IProgressMonitor;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class MassSpectrumReaderVersion22 extends AbstractMassSpectraReader {

	public static final String VERSION = "mzXML_2.2";

	private static final Logger logger = Logger.getLogger(MassSpectrumReaderVersion22.class);

	private final boolean library;

	public MassSpectrumReaderVersion22() {

		this(false);
	}

	/**
	 * @param library
	 *            true to read library mass spectra for a database, false for standalone mass spectra
	 */
	public MassSpectrumReaderVersion22(boolean library) {

		this.library = library;
	}

	@Override
	public IMassSpectra read(File file, IProgressMonitor monitor) throws IOException {

		IRegularMassSpectrum massSpectrum = null;

		try {
			DocumentBuilderFactory documentBuilderFactory = XmlParserFactory.createDocumentBuilderFactory();
			documentBuilderFactory.setNamespaceAware(true);

			DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
			Document document = documentBuilder.parse(file);
			NodeList nodeList = document.getElementsByTagName(AbstractReader.NODE_MS_RUN);

			JAXBContext jaxbContext = JAXBContext.newInstance(ObjectFactory.class);
			Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
			MsRun msRun = (MsRun)unmarshaller.unmarshal(nodeList.item(0));

			massSpectrum = library ? new RegularLibraryMassSpectrum() : new StandaloneMassSpectrum();
			massSpectrum.setIdentifier(file.getName());
			readMassSpectrumType(msRun.getDataProcessing(), massSpectrum);
			if(massSpectrum instanceof IStandaloneMassSpectrum standaloneMassSpectrum) {
				standaloneMassSpectrum.setFile(file);
				readEditHistory(msRun.getDataProcessing(), standaloneMassSpectrum);
			}

			List<Scan> scans = msRun.getScan();
			monitor.beginTask(ConverterMessages.readScans, scans.size());
			for(Scan scan : scans) {
				readRegularMassSpectrum(scan, massSpectrum);
				if(massSpectrum instanceof IStandaloneMassSpectrum standaloneMassSpectrum) {
					readStandaloneMassSpectrum(scan, standaloneMassSpectrum);
				}
				monitor.worked(1);
			}
		} catch(SAXException e) {
			logger.warn(e);
		} catch(JAXBException e) {
			logger.warn(e);
		} catch(ParserConfigurationException e) {
			logger.warn(e);
		}

		IVendorMassSpectra massSpectra = new VendorMassSpectra();
		massSpectra.setName(file.getName());
		massSpectra.addMassSpectrum(massSpectrum);
		return massSpectra;
	}

	private void readRegularMassSpectrum(Scan scan, IRegularMassSpectrum massSpectrum) {

		/*
		 * Polarity
		 */
		String polarity = scan.getPolarity();
		if(polarity != null && !polarity.isEmpty()) {
			if(polarity.equals("+")) {
				massSpectrum.setPolarity(Polarity.POSITIVE);
			} else if(polarity.equals("-")) {
				massSpectrum.setPolarity(Polarity.NEGATIVE);
			}
		}
		/*
		 * Get the ions.
		 */
		Peaks peaks = scan.getPeaks();
		double[] values = ByteReaderVersion2.readValues(peaks.getValue(), peaks.getByteOrder(), peaks.getPrecision());
		for(int peakIndex = 0; peakIndex < values.length - 1; peakIndex += 2) {
			/*
			 * Get m/z and intensity (m/z-int)
			 */
			massSpectrum.addIon(new VendorIon(values[peakIndex], (float)values[peakIndex + 1]), false);
		}
	}

	private void readStandaloneMassSpectrum(Scan scan, IStandaloneMassSpectrum massSpectrum) {

		/*
		 * Plate
		 */
		Maldi maldi = scan.getMaldi();
		if(maldi != null) {
			massSpectrum.setPlate(maldi.getPlateID());
			massSpectrum.setPosition(maldi.getSpotID());
		}
	}

	private void readMassSpectrumType(List<DataProcessing> dataProcessings, IRegularMassSpectrum massSpectrum) {

		for(DataProcessing dataProcessing : dataProcessings) {
			if(Boolean.TRUE.equals(dataProcessing.isCentroided())) {
				massSpectrum.setMassSpectrumType(MassSpectrumType.CENTROID);
			} else {
				massSpectrum.setMassSpectrumType(MassSpectrumType.PROFILE);
			}
		}
	}

	private void readEditHistory(List<DataProcessing> dataProcessings, IStandaloneMassSpectrum massSpectrum) {

		for(DataProcessing dataProcessing : dataProcessings) {
			Software software = dataProcessing.getSoftware();
			if(software != null) {
				String editor = software.getName() + " " + software.getVersion();
				Date date = new Date();
				XMLGregorianCalendar completionTime = software.getCompletionTime();
				if(completionTime != null) {
					date = completionTime.toGregorianCalendar().getTime();
				}
				massSpectrum.getEditHistory().add(new EditInformation(date, software.getType(), editor));
			}
		}
	}
}
