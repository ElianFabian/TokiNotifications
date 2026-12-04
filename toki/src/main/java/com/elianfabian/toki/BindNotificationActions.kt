package com.elianfabian.toki

internal class NotificationActionIdentity(key: String, id: Int) {
	private val notification = listOf(key, id.toString())

	init {
		requireValidKey(key)
	}

	fun bindTarget(target: TokiTarget, placement: List<String>): TokiTarget {
		if (target !is TokiTarget.Handler) {
			return target
		}
		return TokiTarget.Handler(
			kind = target.kind,
			handlerName = target.handlerName,
			action = target.action,
			identity = notification + placement + target.actionType,
		)
	}

	fun bindButton(button: TokiAction, occurrence: Int, surface: String = "buttons", presentation: List<String> = emptyList()): TokiAction {
		require(occurrence >= 0) { "Action occurrence must be nonnegative" }
		if (button.target !is TokiTarget.Handler) return button
		val placement = presentation + listOf(surface, button.id, occurrence.toString())
		return button.copy(target = bindTarget(button.target, placement))
	}

	fun bind(spec: TokiNotification, presentation: List<String> = emptyList()): TokiNotification {
		fun bindTarget(target: TokiTarget, slot: String): TokiTarget = bindTarget(target, presentation + slot)

		fun bindActions(actions: List<TokiAction>, surface: String): List<TokiAction> {
			val occurrences = mutableMapOf<String, Int>()
			return actions.map { button ->
				val target = button.target
				if (target !is TokiTarget.Handler) {
					return@map button
				}
				val occurrence = occurrences[button.id] ?: 0
				occurrences[button.id] = occurrence + 1
				bindButton(button = button, occurrence = occurrence, surface = surface, presentation = presentation)
			}
		}

		return spec.copy(
			open = spec.open?.let { bindTarget(it, "open") },
			onDismiss = spec.onDismiss?.let { bindTarget(it, "dismiss") },
			actions = bindActions(spec.actions, "buttons"),
			invisibleActions = bindActions(spec.invisibleActions, "invisible"),
			publicVersion = spec.publicVersion?.let { bind(it, presentation + "public") },
			bubble = when (val bubble = spec.bubble) {
				is TokiBubble -> bubble.copy(onDismiss = bubble.onDismiss?.let { bindTarget(it, "bubble-dismiss") })
				is TokiShortcutBubble -> bubble.copy(onDismiss = bubble.onDismiss?.let { bindTarget(it, "shortcut-dismiss") })
				null -> null
			},
			tv = spec.tv?.let { it.copy(open = it.open?.let { target -> bindTarget(target, "tv-open") }, onDismiss = it.onDismiss?.let { target -> bindTarget(target, "tv-dismiss") }) },
			projected = spec.projected?.let { it.copy(open = it.open?.let { target -> bindTarget(target, "projected-open") }) },
			wearable = spec.wearable?.let { it.copy(actions = bindActions(it.actions, "wearable")) },
			car = spec.car?.let { options ->
				options.copy(unreadConversation = options.unreadConversation?.let { conversation ->
					conversation.copy(
						onRead = conversation.onRead?.let { bindTarget(it, "car-read") },
						reply = conversation.reply?.let { it.copy(target = bindTarget(it.target, "car-reply")) },
					)
				})
			},
			style = spec.style.mapTemplate { style ->
				when (style) {
					is TokiCallStyle -> style.copy(
						call = when (val call = style.call) {
							is TokiCallActions.Incoming -> call.copy(decline = bindTarget(call.decline, "decline"), answer = bindTarget(call.answer, "answer"))
							is TokiCallActions.Ongoing -> call.copy(hangUp = bindTarget(call.hangUp, "hang-up"))
							is TokiCallActions.Screening -> call.copy(hangUp = bindTarget(call.hangUp, "hang-up"), answer = bindTarget(call.answer, "answer"))
						}
					)
					else -> style
				}
			},
		)
	}
}
