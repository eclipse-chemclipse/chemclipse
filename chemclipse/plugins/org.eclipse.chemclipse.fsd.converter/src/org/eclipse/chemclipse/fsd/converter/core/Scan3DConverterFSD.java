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
package org.eclipse.chemclipse.fsd.converter.core;

import java.io.File;
import java.util.List;

import org.eclipse.chemclipse.converter.core.Converter;
import org.eclipse.chemclipse.converter.exceptions.NoConverterAvailableException;
import org.eclipse.chemclipse.converter.scan.IScanConverterSupport;
import org.eclipse.chemclipse.converter.scan.ScanConverterSupport;
import org.eclipse.chemclipse.converter.scan.ScanSupplier;
import org.eclipse.chemclipse.fsd.model.core.ISpectrumFSD;
import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.processing.DataCategory;
import org.eclipse.chemclipse.processing.core.IProcessingInfo;
import org.eclipse.chemclipse.processing.core.ProcessingInfo;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.IConfigurationElement;
import org.eclipse.core.runtime.IExtensionRegistry;
import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.Platform;

public class Scan3DConverterFSD {

	private static final Logger logger = Logger.getLogger(Scan3DConverterFSD.class);
	private static final String EXTENSION_POINT = "org.eclipse.chemclipse.fsd.converter.3DscanSupplier";

	/**
	 * This class has only static methods.
	 */
	private Scan3DConverterFSD() {

	}

	public static IProcessingInfo<List<ISpectrumFSD>> convert(final File file, final String converterId, final IProgressMonitor monitor) {

		IProcessingInfo<List<ISpectrumFSD>> processingInfo = new ProcessingInfo<>();
		/*
		 * Do not use a safe runnable here, because an object must
		 * be returned or null.
		 */
		IScan3DImportConverter importConverter = getScanImportConverter(converterId);
		if(importConverter != null) {
			processingInfo = importConverter.convert(file, monitor);
		}
		return processingInfo;
	}

	public static IProcessingInfo<List<ISpectrumFSD>> convert(final File file, final IProgressMonitor monitor) {

		return getScan(file, monitor);
	}

	/**
	 * If no suitable parser was found, null will be returned.
	 *
	 * @param file
	 * @param overview
	 * @param monitor
	 * @return {@link IProcessingInfo}
	 */
	private static IProcessingInfo<List<ISpectrumFSD>> getScan(final File file, IProgressMonitor monitor) {

		IProcessingInfo<List<ISpectrumFSD>> processingInfo = new ProcessingInfo<>();
		IScanConverterSupport converterSupport = getScanConverterSupport();
		try {
			List<String> availableConverterIds = converterSupport.getAvailableConverterIds(file);
			for(String converterId : availableConverterIds) {
				/*
				 * Do not use a safe runnable here, because an object must
				 * be returned or null.
				 */
				IScan3DImportConverter importConverter = getScanImportConverter(converterId);
				if(importConverter != null) {
					processingInfo = importConverter.convert(file, monitor);
					if(!processingInfo.hasErrorMessages()) {
						return processingInfo;
					}
				}
			}
		} catch(NoConverterAvailableException e) {
			logger.info(e);
		}
		return processingInfo;
	}

	public static IProcessingInfo<File> convert(final File file, final List<ISpectrumFSD> spectra, final String converterId, final IProgressMonitor monitor) {

		IProcessingInfo<File> processingInfo = new ProcessingInfo<>();
		/*
		 * Do not use a safe runnable here, because an object must
		 * be returned or null.
		 */
		IScan3DExportConverter exportConverter = getScanExportConverter(converterId);
		if(exportConverter != null) {
			processingInfo = exportConverter.convert(file, spectra, monitor);
		}
		return processingInfo;
	}

	private static IScan3DImportConverter getScanImportConverter(final String converterId) {

		IConfigurationElement element;
		element = getConfigurationElement(converterId);
		IScan3DImportConverter instance = null;
		if(element != null) {
			try {
				instance = (IScan3DImportConverter)element.createExecutableExtension(Converter.IMPORT_CONVERTER);
			} catch(CoreException e) {
				logger.error(e);
			}
		}
		return instance;
	}

	private static IScan3DExportConverter getScanExportConverter(final String converterId) {

		IConfigurationElement element;
		element = getConfigurationElement(converterId);
		IScan3DExportConverter instance = null;
		if(element != null) {
			try {
				instance = (IScan3DExportConverter)element.createExecutableExtension(Converter.EXPORT_CONVERTER);
			} catch(CoreException e) {
				logger.error(e);
			}
		}
		return instance;
	}

	private static IConfigurationElement getConfigurationElement(final String converterId) {

		if("".equals(converterId)) {
			return null;
		}
		IExtensionRegistry registry = Platform.getExtensionRegistry();
		IConfigurationElement[] elements = registry.getConfigurationElementsFor(EXTENSION_POINT);
		for(IConfigurationElement element : elements) {
			if(element.getAttribute(Converter.ID).equals(converterId)) {
				return element;
			}
		}
		return null;
	}

	public static IScanConverterSupport getScanConverterSupport() {

		ScanSupplier supplier;
		ScanConverterSupport converterSupport = new ScanConverterSupport(DataCategory.FSD);
		IExtensionRegistry registry = Platform.getExtensionRegistry();
		IConfigurationElement[] extensions = registry.getConfigurationElementsFor(EXTENSION_POINT);
		for(IConfigurationElement element : extensions) {
			/*
			 * Set the values to the ChromatogramSupplier instance first before
			 * validating them.<br/> Why? Because the return value of
			 * element.getAttribute(...) could be null. If the element is null
			 * and stored in a ChromatogramSupplier instance it will be at least
			 * "".
			 */
			supplier = new ScanSupplier();
			supplier.setFileExtension(element.getAttribute(Converter.FILE_EXTENSION));
			supplier.setFileName(element.getAttribute(Converter.FILE_NAME));
			supplier.setDirectoryExtension(element.getAttribute(Converter.DIRECTORY_EXTENSION));
			/*
			 * Check if these values contain not allowed characters. If yes than
			 * do not add the supplier to the supported converter list.
			 */
			if(Converter.isValid(supplier.getFileExtension()) && Converter.isValid(supplier.getFileName()) && Converter.isValid(supplier.getDirectoryExtension())) {
				supplier.setId(element.getAttribute(Converter.ID));
				supplier.setDescription(element.getAttribute(Converter.DESCRIPTION));
				supplier.setFilterName(element.getAttribute(Converter.FILTER_NAME));
				supplier.setExportable(Boolean.valueOf(element.getAttribute(Converter.IS_EXPORTABLE)));
				supplier.setImportable(Boolean.valueOf(element.getAttribute(Converter.IS_IMPORTABLE)));
				supplier.setMagicNumberMatcher(Converter.getMagicNumberMatcher(element));
				supplier.setFileContentMatcher(Converter.getFileContentMatcher(element));
				converterSupport.add(supplier);
			}
		}
		return converterSupport;
	}
}
