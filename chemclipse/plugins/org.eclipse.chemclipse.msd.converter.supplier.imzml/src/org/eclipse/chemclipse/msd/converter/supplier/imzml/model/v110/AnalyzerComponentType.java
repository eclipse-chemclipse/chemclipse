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

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * This element must be used to describe an Analyzer Component Type.
 * This is a PRIDE3-specific modification of the core imzML schema
 * that does not have any impact on the base schema validation.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AnalyzerComponentType")
public class AnalyzerComponentType extends ComponentType {

}
