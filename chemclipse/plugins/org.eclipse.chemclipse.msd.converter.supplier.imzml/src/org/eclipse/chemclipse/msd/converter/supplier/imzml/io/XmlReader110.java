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
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.CVParamType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.MzMLType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ObjectFactory;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ParamGroupType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ReferenceableParamGroupRefType;
import org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110.ReferenceableParamGroupType;
import org.eclipse.chemclipse.support.xml.XmlParserFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class XmlReader110 {

	public static final String VERSION = "1.1.0";

	/*
	 * Imaging MS ontology, see https://github.com/imzML/imzML
	 */
	public static final String UNIVERSALLY_UNIQUE_IDENTIFIER = "IMS:1000080";
	public static final String CONTINUOUS = "IMS:1000030";
	public static final String PROCESSED = "IMS:1000031";
	public static final String POSITION_X = "IMS:1000050";
	public static final String POSITION_Y = "IMS:1000051";
	public static final String POSITION_Z = "IMS:1000052";
	public static final String EXTERNAL_OFFSET = "IMS:1000102";
	public static final String EXTERNAL_ARRAY_LENGTH = "IMS:1000103";
	public static final String EXTERNAL_ENCODED_LENGTH = "IMS:1000104";
	/*
	 * PSI-MS ontology
	 */
	public static final String MZ_ARRAY = "MS:1000514";
	public static final String INTENSITY_ARRAY = "MS:1000515";
	public static final String ZLIB_COMPRESSION = "MS:1000574";
	public static final String NO_COMPRESSION = "MS:1000576";

	private XmlReader110() {

	}

	public static MzMLType getMzML(File file) throws SAXException, IOException, JAXBException, ParserConfigurationException {

		DocumentBuilderFactory documentBuilderFactory = XmlParserFactory.createDocumentBuilderFactory();
		documentBuilderFactory.setNamespaceAware(true);

		DocumentBuilder documentBuilder = documentBuilderFactory.newDocumentBuilder();
		Document document = documentBuilder.parse(file);
		NodeList topNode = document.getElementsByTagNameNS("*", "mzML");
		if(topNode.getLength() == 0) {
			throw new IOException("The file contains no mzML element.");
		}

		JAXBContext jaxbContext = JAXBContext.newInstance(ObjectFactory.class);
		Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
		return unmarshaller.unmarshal(topNode.item(0), MzMLType.class).getValue();
	}

	/**
	 * Returns the cvParams of the group including those of the referenced param groups.
	 */
	public static List<CVParamType> getCvParams(ParamGroupType paramGroup) {

		List<CVParamType> cvParams = new ArrayList<>();
		if(paramGroup == null) {
			return cvParams;
		}
		for(ReferenceableParamGroupRefType reference : paramGroup.getReferenceableParamGroupRef()) {
			if(reference.getRef() instanceof ReferenceableParamGroupType referenceableParamGroup) {
				cvParams.addAll(referenceableParamGroup.getCvParam());
			}
		}
		cvParams.addAll(paramGroup.getCvParam());
		return cvParams;
	}

	public static CVParamType getCvParam(List<CVParamType> cvParams, String accession) {

		for(CVParamType cvParam : cvParams) {
			if(accession.equals(cvParam.getAccession())) {
				return cvParam;
			}
		}
		return null;
	}

	public static boolean hasCvParam(List<CVParamType> cvParams, String accession) {

		return getCvParam(cvParams, accession) != null;
	}

	public static String getValue(List<CVParamType> cvParams, String accession) {

		CVParamType cvParam = getCvParam(cvParams, accession);
		return cvParam != null ? cvParam.getValue() : null;
	}

	public static long getLong(List<CVParamType> cvParams, String accession, long defaultValue) {

		String value = getValue(cvParams, accession);
		if(value == null || value.isBlank()) {
			return defaultValue;
		}
		try {
			return Long.parseLong(value.trim());
		} catch(NumberFormatException e) {
			/*
			 * Some writers store integers as floating point numbers.
			 */
			try {
				return (long)Double.parseDouble(value.trim());
			} catch(NumberFormatException e1) {
				return defaultValue;
			}
		}
	}
}
