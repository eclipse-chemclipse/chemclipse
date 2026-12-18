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
package org.eclipse.chemclipse.msd.converter.supplier.imzml.model.v110;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * List with the different components used in the mass spectrometer. At least one source, one mass analyzer and one detector need to be specified.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ComponentListType", propOrder = {"source", "analyzer", "detector"})
public class ComponentListType {

	@XmlElement(required = true)
	protected List<SourceComponentType> source;

	@XmlElement(required = true)
	protected List<AnalyzerComponentType> analyzer;

	@XmlElement(required = true)
	protected List<DetectorComponentType> detector;

	@XmlAttribute(name = "count", required = true)
	@XmlSchemaType(name = "nonNegativeInteger")
	protected BigInteger count;

	public List<SourceComponentType> getSource() {

		if(source == null) {
			source = new ArrayList<>();
		}
		return this.source;
	}

	public List<AnalyzerComponentType> getAnalyzer() {

		if(analyzer == null) {
			analyzer = new ArrayList<>();
		}
		return this.analyzer;
	}

	public List<DetectorComponentType> getDetector() {

		if(detector == null) {
			detector = new ArrayList<>();
		}
		return this.detector;
	}

	public BigInteger getCount() {

		return count;
	}

	public void setCount(BigInteger value) {

		this.count = value;
	}
}
