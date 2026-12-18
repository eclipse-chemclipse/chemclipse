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

import javax.xml.namespace.QName;

import jakarta.xml.bind.JAXBElement;
import jakarta.xml.bind.annotation.XmlElementDecl;
import jakarta.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class ObjectFactory {

	private final static QName _MzML_QNAME = new QName("http://psi.hupo.org/ms/mzml", "mzML");

	public ObjectFactory() {

	}

	public MzMLType createMzMLType() {

		return new MzMLType();
	}

	public FileDescriptionType createFileDescriptionType() {

		return new FileDescriptionType();
	}

	public SourceFileListType createSourceFileListType() {

		return new SourceFileListType();
	}

	public SourceFileType createSourceFileType() {

		return new SourceFileType();
	}

	public CVType createCVType() {

		return new CVType();
	}

	public CVListType createCVListType() {

		return new CVListType();
	}

	public ReferenceableParamGroupListType createReferenceableParamGroupListType() {

		return new ReferenceableParamGroupListType();
	}

	public ParamGroupType createParamGroupType() {

		return new ParamGroupType();
	}

	public ReferenceableParamGroupType createReferenceableParamGroupType() {

		return new ReferenceableParamGroupType();
	}

	public CVParamType createCVParamType() {

		return new CVParamType();
	}

	public UserParamType createUserParamType() {

		return new UserParamType();
	}

	public ReferenceableParamGroupRefType createReferenceableParamGroupRefType() {

		return new ReferenceableParamGroupRefType();
	}

	public SampleListType createSampleListType() {

		return new SampleListType();
	}

	public SampleType createSampleType() {

		return new SampleType();
	}

	public InstrumentConfigurationListType createInstrumentConfigurationListType() {

		return new InstrumentConfigurationListType();
	}

	public ComponentType createComponentType() {

		return new ComponentType();
	}

	public SourceComponentType createSourceComponentType() {

		return new SourceComponentType();
	}

	public DetectorComponentType createDetectorComponentType() {

		return new DetectorComponentType();
	}

	public AnalyzerComponentType createAnalyzerComponentType() {

		return new AnalyzerComponentType();
	}

	public ComponentListType createComponentListType() {

		return new ComponentListType();
	}

	public InstrumentConfigurationType createInstrumentConfigurationType() {

		return new InstrumentConfigurationType();
	}

	public SoftwareRefType createSoftwareRefType() {

		return new SoftwareRefType();
	}

	public SoftwareListType createSoftwareListType() {

		return new SoftwareListType();
	}

	public SoftwareType createSoftwareType() {

		return new SoftwareType();
	}

	public DataProcessingListType createDataProcessingListType() {

		return new DataProcessingListType();
	}

	public DataProcessingType createDataProcessingType() {

		return new DataProcessingType();
	}

	public ProcessingMethodType createProcessingMethodType() {

		return new ProcessingMethodType();
	}

	public ScanSettingsListType createScanSettingsListType() {

		return new ScanSettingsListType();
	}

	public ScanSettingsType createScanSettingsType() {

		return new ScanSettingsType();
	}

	public TargetListType createTargetListType() {

		return new TargetListType();
	}

	public RunType createRunType() {

		return new RunType();
	}

	public SourceFileRefType createSourceFileRefType() {

		return new SourceFileRefType();
	}

	public SourceFileRefListType createSourceFileRefListType() {

		return new SourceFileRefListType();
	}

	public SpectrumListType createSpectrumListType() {

		return new SpectrumListType();
	}

	public ScanWindowListType createScanWindowListType() {

		return new ScanWindowListType();
	}

	public ScanListType createScanListType() {

		return new ScanListType();
	}

	public ScanType createScanType() {

		return new ScanType();
	}

	public PrecursorListType createPrecursorListType() {

		return new PrecursorListType();
	}

	public PrecursorType createPrecursorType() {

		return new PrecursorType();
	}

	public SelectedIonListType createSelectedIonListType() {

		return new SelectedIonListType();
	}

	public ProductListType createProductListType() {

		return new ProductListType();
	}

	public ProductType createProductType() {

		return new ProductType();
	}

	public BinaryDataArrayListType createBinaryDataArrayListType() {

		return new BinaryDataArrayListType();
	}

	public BinaryDataArrayType createBinaryDataArrayType() {

		return new BinaryDataArrayType();
	}

	public SpectrumType createSpectrumType() {

		return new SpectrumType();
	}

	public ChromatogramListType createChromatogramListType() {

		return new ChromatogramListType();
	}

	public ChromatogramType createChromatogramType() {

		return new ChromatogramType();
	}

	@XmlElementDecl(namespace = "http://psi.hupo.org/ms/mzml", name = "mzML")
	public JAXBElement<MzMLType> createMzML(MzMLType value) {

		return new JAXBElement<>(_MzML_QNAME, MzMLType.class, null, value);
	}
}
