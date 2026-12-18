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
package org.eclipse.chemclipse.ux.extension.xxd.ui.services;

import org.eclipse.chemclipse.processing.converter.ISupplierFileIdentifier;
import org.eclipse.chemclipse.ux.extension.xxd.ui.editors.ImageEditorMSI;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;

@Component(service = {IEditorService.class}, configurationPolicy = ConfigurationPolicy.OPTIONAL)
public class EditorServiceMSI implements IEditorService {

	@Override
	public String getLabel() {

		return "ChemClipse Editor (MSI)";
	}

	@Override
	public String getType() {

		return ISupplierFileIdentifier.TYPE_MSI;
	}

	@Override
	public String getElementId() {

		return ImageEditorMSI.ID;
	}

	@Override
	public String getContributionURI() {

		return ImageEditorMSI.CONTRIBUTION_URI;
	}

	@Override
	public String getIconURI() {

		return ImageEditorMSI.ICON_URI;
	}

	@Override
	public String getTooltip() {

		return ImageEditorMSI.TOOLTIP;
	}
}
