/*******************************************************************************
 * Copyright (c) 2023, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.msd.converter.supplier.mzml.io;

import java.util.zip.DataFormatException;

import org.apache.commons.lang3.tuple.Pair;
import org.eclipse.chemclipse.msd.converter.supplier.mzml.converter.model.VendorIon;
import org.eclipse.chemclipse.msd.converter.supplier.mzml.converter.model.VendorIonMSn;
import org.eclipse.chemclipse.msd.model.core.IIonTransition;
import org.eclipse.chemclipse.msd.model.core.IRegularMassSpectrum;
import org.eclipse.chemclipse.msd.model.core.IScanMSD;
import org.eclipse.chemclipse.msd.model.core.MassSpectrumType;
import org.eclipse.chemclipse.msd.model.core.Polarity;
import org.eclipse.chemclipse.msd.model.implementation.IonTransition;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.io.BinaryReader110;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.io.XmlReader110;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.BinaryDataArrayType;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.CVParamType;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.FileDescriptionType;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.MzMLType;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.ParamGroupType;
import org.eclipse.chemclipse.xxd.converter.supplier.mzml.model.v110.SpectrumType;

public class XmlMassSpectrumReader {

	private XmlMassSpectrumReader() {

	}

	/**
	 * Sets the properties shared by all regular mass spectra,
	 * e.g. mass spectrum type, polarity, MS level, precursor and ions.
	 */
	public static void readMassSpectrum(MzMLType mzML, SpectrumType spectrum, IRegularMassSpectrum massSpectrum) throws DataFormatException {

		FileDescriptionType fileDescription = mzML.getFileDescription();
		if(fileDescription != null) {
			ParamGroupType fileContent = fileDescription.getFileContent();
			for(CVParamType cvParam : fileContent.getCvParam()) {
				if(cvParam.getAccession().equals("MS:1000579")) {
					if(cvParam.getName().equals("MS1 spectrum")) {
						massSpectrum.setMassSpectrometer((short)1);
					}
				}
			}
		}

		for(CVParamType cvParam : spectrum.getCvParam()) {
			if(cvParam.getAccession().equals("MS:1000127") && cvParam.getName().equals("centroid spectrum")) {
				massSpectrum.setMassSpectrumType(MassSpectrumType.CENTROID);
			} else if(cvParam.getAccession().equals("MS:1000128") && cvParam.getName().equals("profile spectrum")) {
				massSpectrum.setMassSpectrumType(MassSpectrumType.PROFILE);
			}

			if(cvParam.getAccession().equals("MS:1000129") && cvParam.getName().equals("negative scan")) {
				massSpectrum.setPolarity(Polarity.NEGATIVE);
			} else if(cvParam.getAccession().equals("MS:1000130") && cvParam.getName().equals("positive scan")) {
				massSpectrum.setPolarity(Polarity.POSITIVE);
			}

			if(cvParam.getAccession().equals("MS:1000511") && cvParam.getName().equals("ms level")) {
				massSpectrum.setMassSpectrometer(Short.parseShort(cvParam.getValue()));
			}
		}

		double[] mzs = null;
		double[] intensities = null;

		for(BinaryDataArrayType binaryDataArrayType : spectrum.getBinaryDataArrayList().getBinaryDataArray()) {
			Pair<String, double[]> binaryData = BinaryReader110.parseBinaryData(binaryDataArrayType);
			if(binaryData.getKey().equals("m/z")) {
				mzs = binaryData.getValue();
			} else if(binaryData.getKey().equals("intensity")) {
				intensities = binaryData.getValue();
			}
		}

		if(massSpectrum.getMassSpectrometer() > 1) {
			double selectedIon = XmlReader110.getSelectedIon(spectrum);
			massSpectrum.setPrecursorIon(selectedIon);
			double collisionEnergy = XmlReader110.getCollisionEnergy(spectrum);
			addIons(intensities, mzs, massSpectrum, selectedIon, collisionEnergy);
		} else {
			addIons(intensities, mzs, massSpectrum);
		}
	}

	private static void addIons(double[] intensities, double[] mzs, IScanMSD massSpectrum) {

		int ions = Math.min(mzs.length, intensities.length);
		for(int i = 0; i < ions; i++) {
			massSpectrum.addIon(new VendorIon(mzs[i], (float)intensities[i]), false);
		}
	}

	private static void addIons(double[] intensities, double[] mzs, IScanMSD massSpectrum, double selectedIon, double collisionEnergy) {

		int ions = Math.min(mzs.length, intensities.length);
		for(int i = 0; i < ions; i++) {
			IIonTransition ionTransition = new IonTransition(selectedIon, mzs[i], collisionEnergy, 1, 1, 0);
			massSpectrum.addIon(new VendorIonMSn(mzs[i], (float)intensities[i], ionTransition), false);
		}
	}
}
