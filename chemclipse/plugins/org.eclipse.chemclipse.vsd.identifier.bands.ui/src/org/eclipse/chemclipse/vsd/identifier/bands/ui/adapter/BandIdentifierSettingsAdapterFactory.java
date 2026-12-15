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
package org.eclipse.chemclipse.vsd.identifier.bands.ui.adapter;

import org.eclipse.chemclipse.ux.extension.ui.methods.SettingsUIProvider;
import org.eclipse.chemclipse.vsd.identifier.bands.settings.BandIdentifierSettings;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.swt.BandsSettingsEditor;
import org.eclipse.core.runtime.IAdapterFactory;

/**
 * Replaces the generated settings page of the band identifier by a table editor.
 */
public class BandIdentifierSettingsAdapterFactory implements IAdapterFactory {

	@Override
	public <T> T getAdapter(Object adaptableObject, Class<T> adapterType) {

		if(adaptableObject instanceof BandIdentifierSettings settings) {
			if(adapterType == SettingsUIProvider.class) {
				return adapterType.cast(createSettingsUIProvider(settings));
			}
		}
		return null;
	}

	@Override
	public Class<?>[] getAdapterList() {

		return new Class<?>[]{SettingsUIProvider.class};
	}

	private static SettingsUIProvider<BandIdentifierSettings> createSettingsUIProvider(BandIdentifierSettings adaptedSettings) {

		return (parent, preferences, _) -> {
			BandIdentifierSettings userSettings = preferences.getUserSettings();
			return new BandsSettingsEditor(parent, preferences, userSettings == null ? adaptedSettings : userSettings);
		};
	}
}
