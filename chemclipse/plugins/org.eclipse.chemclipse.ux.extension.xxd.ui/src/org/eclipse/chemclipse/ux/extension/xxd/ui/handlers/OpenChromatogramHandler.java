/*******************************************************************************
 * Copyright (c) 2019, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Christoph Läubrich - initial API and implementation
 * Matthias Mailänder - open all chromatogram detector types at once
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.handlers;

import java.io.File;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import org.eclipse.chemclipse.model.types.DataType;
import org.eclipse.chemclipse.processing.converter.ISupplier;
import org.eclipse.chemclipse.processing.converter.ISupplierFileIdentifier;
import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.chemclipse.ux.extension.ui.provider.ISupplierFileEditorSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.chemclipse.ux.extension.xxd.ui.preferences.PreferenceSupplier;
import org.eclipse.chemclipse.ux.extension.xxd.ui.wizards.InputEntriesWizard;
import org.eclipse.chemclipse.ux.extension.xxd.ui.wizards.InputWizardSettings;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.swt.widgets.Shell;

import jakarta.inject.Named;

public class OpenChromatogramHandler {

	private static final DataType[] DATA_TYPES = { //
			DataType.MSD, //
			DataType.CSD, //
			DataType.WSD, //
			DataType.VSD, //
			DataType.FSD, //
			DataType.DSD //
	};

	@CanExecute
	public boolean canExecute(IEclipseContext context) {

		return Perspectives.isActive(context, Perspectives.DATA_ANALYSIS, Perspectives.HPLC_DAD);
	}

	@Execute
	public void execute(@Named(IServiceConstants.ACTIVE_SHELL) Shell shell) {

		InputWizardSettings inputWizardSettings = InputWizardSettings.create(Activator.getDefault().getPreferenceStore(), PreferenceSupplier.P_FILTER_PATH_CHROMATOGRAM, DATA_TYPES);
		inputWizardSettings.setTitle(ExtensionMessages.openChromatogramFiles);
		inputWizardSettings.setDescription(ExtensionMessages.selectFilesToBeOpened);
		Map<File, Map<ISupplierFileIdentifier, Collection<ISupplier>>> selected = InputEntriesWizard.openWizard(shell, inputWizardSettings);
		for(Entry<File, Map<ISupplierFileIdentifier, Collection<ISupplier>>> entry : selected.entrySet()) {
			File file = entry.getKey();
			for(Entry<ISupplierFileIdentifier, Collection<ISupplier>> supplier : entry.getValue().entrySet()) {
				ISupplierFileIdentifier identifier = supplier.getKey();
				if(identifier instanceof ISupplierFileEditorSupport supplierFileEditor) {
					for(ISupplier converter : supplier.getValue()) {
						if(supplierFileEditor.openEditor(file, converter)) {
							break;
						}
					}
				}
			}
		}
	}
}
