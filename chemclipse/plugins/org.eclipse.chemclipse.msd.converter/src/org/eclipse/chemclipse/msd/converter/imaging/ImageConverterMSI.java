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
package org.eclipse.chemclipse.msd.converter.imaging;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.converter.core.Converter;
import org.eclipse.chemclipse.converter.exceptions.NoConverterAvailableException;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.msd.converter.massspectrum.MassSpectrumConverter;
import org.eclipse.chemclipse.msd.converter.massspectrum.MassSpectrumConverterSupport;
import org.eclipse.chemclipse.msd.converter.massspectrum.MassSpectrumSupplier;
import org.eclipse.chemclipse.msd.model.core.IMassSpectra;
import org.eclipse.chemclipse.msd.model.imaging.IMassSpectrumImage;
import org.eclipse.chemclipse.msd.model.imaging.IPixelMassSpectrum;
import org.eclipse.chemclipse.msd.model.imaging.MassSpectrumImage;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.core.ProcessingInfo;
import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Platform;

/**
 * Adapts the mass spectrum converters which are flagged to supply mass spectrometry imaging (MSI) data.
 * Each of them is offered as an additional supplier, which arranges
 * the {@link IPixelMassSpectrum} instances of the imported mass spectra as an {@link IMassSpectrumImage}.
 */
public class ImageConverterMSI {

	public static final String ADAPTER_ID_SUFFIX = ".msi.adapter"; //$NON-NLS-1$
	public static final String ADAPTER_LABEL = "MSI Adapter";

	private static final Logger logger = Logger.getLogger(ImageConverterMSI.class);
	private static final String EXTENSION_POINT = "org.eclipse.chemclipse.msd.converter.massSpectrumSupplier"; //$NON-NLS-1$
	private static final String IS_IMAGING = "isImaging"; //$NON-NLS-1$

	/**
	 * This class has only static methods.
	 */
	private ImageConverterMSI() {

	}

	/**
	 * Imports the image from the given file.
	 */
	public static IProcessingInfo<IMassSpectrumImage> convert(File file, IProgressMonitor monitor) {

		IProcessingInfo<IMassSpectrumImage> processingInfo = new ProcessingInfo<>();
		try {
			List<String> converterIds = getImageConverterSupport().getAvailableConverterIds(file);
			for(String converterId : converterIds) {
				processingInfo = convert(file, converterId, monitor);
				if(!processingInfo.hasErrorMessages()) {
					return processingInfo;
				}
			}
			if(converterIds.isEmpty()) {
				addNoConverterAvailableMessage(processingInfo, file);
			}
		} catch(NoConverterAvailableException e) {
			logger.info(e);
			addNoConverterAvailableMessage(processingInfo, file);
		}
		return processingInfo;
	}

	/**
	 * Imports the image from the given file with the given converter.
	 *
	 * @param converterId
	 *            the id of the adapter or of the adapted mass spectrum converter
	 */
	public static IProcessingInfo<IMassSpectrumImage> convert(File file, String converterId, IProgressMonitor monitor) {

		IProcessingInfo<IMassSpectrumImage> processingInfo = new ProcessingInfo<>();
		IProcessingInfo<IMassSpectra> massSpectraInfo = MassSpectrumConverter.convert(file, getMassSpectrumConverterId(converterId), monitor);
		processingInfo.addMessages(massSpectraInfo);
		IMassSpectra massSpectra = massSpectraInfo.hasErrorMessages() ? null : massSpectraInfo.getProcessingResult();
		if(massSpectra == null) {
			if(!processingInfo.hasErrorMessages()) {
				processingInfo.addErrorMessage(ADAPTER_LABEL, "Failed to load the mass spectra from the file: " + file.getAbsolutePath());
			}
			return processingInfo;
		}

		try {
			IMassSpectrumImage image = new MassSpectrumImage(file, massSpectra);
			if(image.isEmpty()) {
				processingInfo.addErrorMessage(ADAPTER_LABEL, "The mass spectra have no pixel coordinates: " + file.getAbsolutePath());
			} else {
				processingInfo.setProcessingResult(image);
			}
		} catch(IllegalArgumentException e) {
			logger.warn(e);
			processingInfo.addErrorMessage(ADAPTER_LABEL, e.getMessage());
		}
		return processingInfo;
	}

	/**
	 * Returns the adapters of the mass spectrum converters, which are flagged to supply imaging data.
	 */
	public static MassSpectrumConverterSupport getImageConverterSupport() {

		MassSpectrumConverterSupport converterSupport = new MassSpectrumConverterSupport();
		IConfigurationElement[] elements = Platform.getExtensionRegistry().getConfigurationElementsFor(EXTENSION_POINT);
		for(IConfigurationElement element : elements) {
			if(!Boolean.parseBoolean(element.getAttribute(IS_IMAGING)) || !Boolean.parseBoolean(element.getAttribute(Converter.IS_IMPORTABLE))) {
				continue;
			}
			MassSpectrumSupplier supplier = new MassSpectrumSupplier();
			supplier.setFileExtension(element.getAttribute(Converter.FILE_EXTENSION));
			supplier.setFileName(element.getAttribute(Converter.FILE_NAME));
			supplier.setDirectoryExtension(element.getAttribute(Converter.DIRECTORY_EXTENSION));
			if(Converter.isValid(supplier.getFileExtension()) && Converter.isValid(supplier.getFileName()) && Converter.isValid(supplier.getDirectoryExtension())) {
				supplier.setId(element.getAttribute(Converter.ID) + ADAPTER_ID_SUFFIX);
				supplier.setDescription(element.getAttribute(Converter.DESCRIPTION));
				supplier.setFilterName(element.getAttribute(Converter.FILTER_NAME) + " [" + ADAPTER_LABEL + "]");
				supplier.setImportable(true);
				supplier.setExportable(false);
				supplier.setMagicNumberMatcher(Converter.getMagicNumberMatcher(element));
				supplier.setFileContentMatcher(Converter.getFileContentMatcher(element));
				converterSupport.add(supplier);
			}
		}
		return converterSupport;
	}

	private static String getMassSpectrumConverterId(String converterId) {

		if(converterId != null && converterId.endsWith(ADAPTER_ID_SUFFIX)) {
			return converterId.substring(0, converterId.length() - ADAPTER_ID_SUFFIX.length());
		}
		return converterId;
	}

	private static void addNoConverterAvailableMessage(IProcessingInfo<IMassSpectrumImage> processingInfo, File file) {

		processingInfo.addWarnMessage(ADAPTER_LABEL, "There is no suitable converter available to load the image from the file: " + file.getAbsolutePath());
	}
}
