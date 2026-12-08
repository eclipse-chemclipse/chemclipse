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
 * Matthias Mailänder - share between the open handlers
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.handlers;

import java.io.File;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import org.eclipse.chemclipse.model.types.DataType;
import org.eclipse.chemclipse.processing.converter.ISupplier;
import org.eclipse.chemclipse.processing.converter.ISupplierFileIdentifier;
import org.eclipse.chemclipse.ux.extension.ui.provider.ISupplierFileEditorSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.chemclipse.ux.extension.xxd.ui.wizards.InputEntriesWizard;
import org.eclipse.chemclipse.ux.extension.xxd.ui.wizards.InputWizardSettings;
import org.eclipse.swt.widgets.Shell;

/**
 * Lets the user select files of the given data types and opens each in its editor.
 */
public abstract class AbstractOpenFilesHandler {

	protected void openFiles(Shell shell, String preferenceKey, String title, DataType... dataTypes) {

		InputWizardSettings inputWizardSettings = InputWizardSettings.create(Activator.getDefault().getPreferenceStore(), preferenceKey, dataTypes);
		inputWizardSettings.setTitle(title);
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
