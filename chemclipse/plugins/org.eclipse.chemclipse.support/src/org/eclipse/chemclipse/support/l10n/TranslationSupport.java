/*******************************************************************************
 * Copyright (c) 2023, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Matthias Mailänder - initial API and implementation
 * Philip Wenig - add a translation cache
 *******************************************************************************/
package org.eclipse.chemclipse.support.l10n;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.chemclipse.support.Activator;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.services.translation.TranslationProviderFactory;
import org.eclipse.e4.core.services.translation.TranslationService;
import org.osgi.framework.FrameworkUtil;

public class TranslationSupport {

	/*
	 * Translating a key resolves the resource bundle via OSGi each time,
	 * which is expensive when called e.g. once per detected peak.
	 */
	private static final Map<String, String> TRANSLATION_CACHE = new ConcurrentHashMap<>();

	public static TranslationService getTranslationService() {

		IEclipseContext context = Activator.getDefault().getEclipseContext();
		TranslationService service = context.get(TranslationService.class);
		if(service == null) {
			if(context.get(TranslationService.LOCALE) == null) {
				context.set(TranslationService.LOCALE, Locale.getDefault());
			}
			service = TranslationProviderFactory.bundleTranslationService(context);
			context.set(TranslationService.class, service);
		}
		return service;
	}

	public static String getContributorURI(Class<?> clazz) {

		return "platform:/plugin/" + FrameworkUtil.getBundle(clazz).getSymbolicName();
	}

	/**
	 * Translates the key in the context of the bundle of the given class.
	 * The result is cached per locale, bundle and key.
	 */
	public static String translate(String key, Class<?> clazz) {

		String cacheKey = Locale.getDefault().toLanguageTag() + "|" + clazz.getName() + "|" + key;
		return TRANSLATION_CACHE.computeIfAbsent(cacheKey, _ -> getTranslationService().translate(key, getContributorURI(clazz)));
	}
}