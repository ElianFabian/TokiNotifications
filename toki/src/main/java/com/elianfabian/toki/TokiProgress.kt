package com.elianfabian.toki

public sealed interface TokiProgress {
    public data object Indeterminate : TokiProgress

    public data class Determinate(public val value: Int, public val max: Int = 100) : TokiProgress {
        init {
            require(max > 0 && value in 0..max) { "Progress must be between zero and a positive maximum" }
        }
    }
}
