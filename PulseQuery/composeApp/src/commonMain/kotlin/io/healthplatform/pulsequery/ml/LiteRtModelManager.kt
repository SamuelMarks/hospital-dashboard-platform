/**
 * On-Device ML (ODML) LiteRT Model Hot-Loading Manager for Kotlin Multiplatform.
 *
 * Implements the LiteRT / Chrome / Android model hot-loading developer tooling described in
 * `[Technical_addendum]_MPAX_PROJECT_PLAN.md`:
 * - Discovers, cryptographically verifies (FIPS 180-4 SHA-256 integrity check over artifact bytes
 *   and manifest metadata), and hot-loads quantized LiteRT (`.litertlm` / `.tflite`) Gemma and
 *   MedGemma models without restarting the application.
 * - Uses strict `kotlin.Result` railway-oriented error handling (`PulseQueryError.Ml`) and
 *   localized `UiErrorKey` state with zero uncaught exceptions.
 */
package io.healthplatform.pulsequery.ml

import io.healthplatform.pulsequery.core.error.PulseQueryError
import io.healthplatform.pulsequery.core.error.UiErrorKey
import io.healthplatform.pulsequery.core.error.UiMessage
import io.healthplatform.pulsequery.core.error.toUiMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

/**
 * Immutable descriptor for a hot-loadable LiteRT On-Device ML (ODML) model artifact.
 *
 *
 * @property modelId Model id value.
 * @property displayName Display name value.
 * @property quantization Quantization value.
 * @property artifactFilename Artifact filename value.
 * @property sha256Checksum Sha256 checksum value.
 * @property targetPlatforms Target platforms value.
 */
@Serializable
data class LiteRtModelDescriptor(
    val modelId: String,
    val displayName: String,
    val quantization: String,
    val artifactFilename: String,
    val sha256Checksum: String,
    val targetPlatforms: List<String>
)

/**
 * Immutable snapshot of the active On-Device ML (LiteRT) hot-loader runtime state.
 *
 *
 * @property availableModels Available models value.
 * @property activeModel Active model value.
 * @property hotLoadCount Hot load count value.
 * @property lastError Last error value.
 */
data class LiteRtRuntimeState(
    val availableModels: List<LiteRtModelDescriptor> = DEFAULT_LITERT_MODELS,
    val activeModel: LiteRtModelDescriptor? = null,
    val hotLoadCount: Int = 0,
    val lastError: UiMessage? = null
) {
    /**
     * Companion constants for [LiteRtRuntimeState].
     */
    companion object {
        /**
         * Canonical SHA-256 digest synchronized with `pulse-query-backend/data/litert_odml_manifest.json`
         * and `pulse-query-backend/data/medgemma_4b_mpax_int4.litertlm`.
         */
        const val MEDGEMMA_4B_INT4_SHA256: String =
            "960cd360fae4125c8e1378be88ff945d1e86aa750de74a532df80ee00767106c"

        /** Default catalog of quantized LiteRT models for Android, Desktop JVM, and Chrome/WebAssembly. */
        val DEFAULT_LITERT_MODELS: List<LiteRtModelDescriptor> = listOf(
            LiteRtModelDescriptor(
                modelId = "litert-medgemma-4b-int4",
                displayName = "LiteRT MedGemma 4B INT4 (On-Device Hot-Load)",
                quantization = "INT4_AWQ",
                artifactFilename = "medgemma_4b_mpax_int4.litertlm",
                sha256Checksum = MEDGEMMA_4B_INT4_SHA256,
                targetPlatforms = listOf("android_arm64", "chrome_wasm_webgpu", "jvm_desktop")
            ),
            LiteRtModelDescriptor(
                modelId = "litert-vaultgemma-2b-int4",
                displayName = "LiteRT VaultGemma 2B DP INT4 (On-Device Privacy)",
                quantization = "INT4_AWQ",
                artifactFilename = "vaultgemma_2b_mpax_int4.litertlm",
                sha256Checksum = "8f434346648f6b96df89dda901c5176b10a6d83961dd3c1ac88b59b2dc327aa4",
                targetPlatforms = listOf("android_arm64", "chrome_wasm_webgpu", "jvm_desktop")
            )
        )
    }
}

/** Compile-time constant defining valid hex chars (`"0123456789abcdefABCDEF"`). */
private const val VALID_HEX_CHARS = "0123456789abcdefABCDEF"
/** Compile-time constant defining sha256 hex len (`64`). */
private const val SHA256_HEX_LEN = 64

/**
 * Manages discovery, cryptographic SHA-256 integrity verification, and live hot-loading of quantized
 * LiteRT models across Kotlin Multiplatform targets (Android, Chrome/Wasm, Desktop JVM, iOS).
 */
class LiteRtModelManager {
    /** Backing mutable state flow broadcasting updates for state. */
    private val _state = MutableStateFlow(LiteRtRuntimeState())

    /** Reactive [StateFlow] of the current [LiteRtRuntimeState]. */
    val state: StateFlow<LiteRtRuntimeState> = _state.asStateFlow()

    /**
     * Validates a 64-character hexadecimal SHA-256 checksum string without throwing exceptions.
     *
     * @param checksum Candidate SHA-256 hex digest.
     * @return `true` if [checksum] is a valid 64-character hexadecimal string.
     */
    fun isValidSha256Hex(checksum: String): Boolean {
        val cleaned = checksum.trim()
        return cleaned.length == SHA256_HEX_LEN && cleaned.all { ch -> VALID_HEX_CHARS.indexOf(ch) >= 0 }
    }

    /**
     * Computes the cryptographic SHA-256 digest of [artifactBytes] and verifies it against
     * [descriptor]'s expected checksum without throwing exceptions.
     *
     * @param descriptor Target [LiteRtModelDescriptor] containing expected checksum metadata.
     * @param artifactBytes Raw binary payload of the `.litertlm` or `.tflite` model bundle.
     * @return [Result] containing the verified 64-char SHA-256 digest, or [PulseQueryError.Ml] on mismatch.
     */
    fun verifyArtifactBytesResult(
        descriptor: LiteRtModelDescriptor,
        artifactBytes: ByteArray
    ): Result<String> {
        if (!isValidSha256Hex(descriptor.sha256Checksum)) {
            return recordErrorAndFail(PulseQueryError.Ml.InvalidChecksumFormat(descriptor.artifactFilename))
        }
        val expected = descriptor.sha256Checksum.trim().lowercase()
        val actual = computeSha256Hex(artifactBytes)
        if (actual != expected) {
            return recordErrorAndFail(
                PulseQueryError.Ml.ChecksumMismatch(
                    artifactFilename = descriptor.artifactFilename,
                    expectedChecksum = expected,
                    actualChecksum = actual
                )
            )
        }
        return Result.success(actual)
    }

    /**
     * Hot-loads a registered LiteRT model by [modelId], optionally verifying raw [artifactBytes]
     * via FIPS 180-4 SHA-256 before activating the model.
     *
     * @param modelId Target LiteRT model identifier.
     * @param artifactBytes Optional binary payload of the `.litertlm` bundle for byte-level SHA-256 verification.
     * @return [Result] wrapping the activated [LiteRtModelDescriptor] or a typed [PulseQueryError.Ml].
     */
    fun hotLoadModelResult(
        modelId: String,
        artifactBytes: ByteArray? = null
    ): Result<LiteRtModelDescriptor> {
        val cleanedId = modelId.trim()
        val descriptor = _state.value.availableModels.firstOrNull { it.modelId == cleanedId }
            ?: return recordErrorAndFail(PulseQueryError.Ml.ModelNotFound(modelId))

        if (artifactBytes != null) {
            verifyArtifactBytesResult(descriptor, artifactBytes).onFailure { err ->
                return Result.failure(err)
            }
        } else if (!isValidSha256Hex(descriptor.sha256Checksum)) {
            return recordErrorAndFail(PulseQueryError.Ml.InvalidChecksumFormat(descriptor.artifactFilename))
        }

        _state.update { current ->
            current.copy(
                activeModel = descriptor,
                hotLoadCount = current.hotLoadCount + 1,
                lastError = null
            )
        }
        return Result.success(descriptor)
    }

    /**
     * Registers a custom [LiteRtModelDescriptor] (e.g., newly fine-tuned LoRA adapter)
     * and hot-loads it if [activateImmediately] is true.
     *
     * @param descriptor Custom LiteRT model descriptor.
     * @param activateImmediately Whether to hot-load the descriptor immediately after registration.
     * @return [Result] wrapping the registered [LiteRtModelDescriptor] or [PulseQueryError.Ml].
     */
    fun registerCustomArtifactResult(
        descriptor: LiteRtModelDescriptor,
        activateImmediately: Boolean
    ): Result<LiteRtModelDescriptor> {
        if (descriptor.modelId.isBlank()) {
            return recordErrorAndFail(
                PulseQueryError.Ml.InvalidDescriptor("Custom LiteRT descriptor requires a non-blank modelId.")
            )
        }

        _state.update { current ->
            val filtered = current.availableModels.filterNot { it.modelId == descriptor.modelId }
            current.copy(
                availableModels = filtered + descriptor,
                lastError = null
            )
        }
        return if (activateImmediately) {
            hotLoadModelResult(descriptor.modelId)
        } else {
            Result.success(descriptor)
        }
    }

    /**
     * Unloads the active on-device LiteRT model and returns to cloud API execution.
     */
    fun unloadActiveModel() {
        _state.update { it.copy(activeModel = null, lastError = null) }
    }

    /**
     * Executes record error and fail.
     *
     * @param error Target error (`PulseQueryError.Ml`) supplied to this operation.
     * @return Computed `Result<T>` produced by record error and fail.
     */
    private fun <T> recordErrorAndFail(error: PulseQueryError.Ml): Result<T> {
        _state.update { current ->
            current.copy(
                lastError = error.toUiMessage(UiErrorKey.LITERT_HOT_LOAD_FAILED)
            )
        }
        return Result.failure(error)
    }
}
