/*******************************************************************************
 * Copyright (c) 2012, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Christoph Läubrich - use {@link IMessageProvider} interface, make a creatable singleton and store the current value
 * Matthias Mailänder - keep only the messages, not the processing result
 *******************************************************************************/
package org.eclipse.chemclipse.processing.ui.support;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.processing.core.IMessageProvider;
import org.eclipse.chemclipse.processing.core.IProcessingMessage;
import org.eclipse.chemclipse.support.events.IChemClipseEvents;
import org.eclipse.e4.core.di.annotations.Creatable;
import org.eclipse.e4.core.services.events.IEventBroker;

import jakarta.inject.Inject;

@Creatable
public class ProcessingInfoUpdateNotifier {

	@Inject
	private IEventBroker eventBroker;

	private IMessageProvider messageProvider;

	public void update(IMessageProvider messageProvider) {

		/*
		 * The provider is often an IProcessingInfo that also holds the processing result,
		 * e.g. a whole mass spectral library. Keep only its messages, otherwise the last
		 * result stays reachable from this singleton after its editor is closed.
		 */
		this.messageProvider = messageProvider == null ? null : detachMessages(messageProvider);
		if(eventBroker != null && this.messageProvider != null) {
			eventBroker.post(IChemClipseEvents.TOPIC_PROCESSING_INFO_UPDATE, this.messageProvider);
		}
	}

	/**
	 * Returns a provider with a copy of the messages only, so that holding it does not keep the processing result alive.
	 */
	public static IMessageProvider detachMessages(IMessageProvider messageProvider) {

		List<IProcessingMessage> messages = new ArrayList<>(messageProvider.getMessages());
		return () -> messages;
	}

	public IMessageProvider getProcessingInfo() {

		return messageProvider;
	}
}
