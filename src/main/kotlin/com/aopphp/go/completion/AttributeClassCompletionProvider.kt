package com.aopphp.go.completion

import com.aopphp.go.psi.NamespaceName
import com.aopphp.go.util.AttributeTargetUtil
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionUtilCore
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.util.ProcessingContext
import com.intellij.util.indexing.FileBasedIndex
import com.jetbrains.php.PhpIndex
import com.jetbrains.php.lang.psi.stubs.indexes.PhpAttributesFQNsIndex

/**
 * Provides completion for PHP 8 Attribute class names inside annotation pointcuts
 * (@execution, @access, @within). Only suggests attribute classes whose target mask
 * is compatible with the enclosing pointcut type:
 *   @execution → TARGET_METHOD or TARGET_FUNCTION
 *   @access    → TARGET_PROPERTY
 *   @within    → TARGET_CLASS
 */
class AttributeClassCompletionProvider : CompletionProvider<CompletionParameters>() {

    override fun addCompletions(
        parameters: CompletionParameters,
        context: ProcessingContext,
        result: CompletionResultSet
    ) {
        // Always inspect the completion copy (parameters.position): it contains the dummy identifier, so the
        // class name is a complete NamespaceName even when the user has erased the last segment and the caret
        // sits right after a separator ("Demo\Attribute\<caret>"). parameters.originalPosition must not be used
        // here: in that case it is the token after the caret (")") and the typed namespace would be lost,
        // so the selected FQN would be inserted after the existing "Demo\Attribute\" a second time.
        val position = parameters.position
        val project = position.project

        // T_NAME_PART → NamespaceName → AnnotatedXxxPointcut
        val namespaceName = position.parent as? NamespaceName
        val requiredBits = AttributeTargetUtil.requiredBitsFor(namespaceName?.parent)

        // Use everything typed before the caret (e.g. "Demo\Attribute\L") as the prefix, so that IntelliJ
        // filters by the full FQN and replaces the whole typed name, not just its last token.
        val prefix = typedPrefix(namespaceName?.text).trimStart('\\')
        val adjustedResult = result.withPrefixMatcher(prefix)

        // Start offset of the NamespaceName in the injected document (offsets before the caret are the same in
        // the completion copy and in the original file), used to remove whatever part of the typed name
        // (e.g. a leading "\") IntelliJ leaves behind on insertion.
        val nsStartOffset = namespaceName?.textRange?.startOffset ?: -1

        // PhpAttributesFQNsIndex is a FileBasedIndex<String, Void> whose keys are the FQNs of all
        // PHP 8 Attribute classes in the project (classes decorated with #[\Attribute]).
        val phpIndex = PhpIndex.getInstance(project)
        for (fqn in FileBasedIndex.getInstance().getAllKeys(PhpAttributesFQNsIndex.KEY, project)) {
            for (phpClass in phpIndex.getClassesByFQN(fqn)) {
                if (!AttributeTargetUtil.isCompatible(phpClass, requiredBits)) continue
                val presentable = phpClass.presentableFQN ?: continue
                adjustedResult.addElement(
                    LookupElementBuilder.createWithSmartPointer(presentable, phpClass)
                        .withIcon(phpClass.getIcon(0))
                        .withInsertHandler { ctx, _ ->
                            // IntelliJ replaces only the prefix-matcher text; anything of the typed name it
                            // leaves behind (e.g. a leading "\") is deleted so we end up with exactly the FQN.
                            if (nsStartOffset >= 0 && ctx.startOffset > nsStartOffset) {
                                ctx.document.deleteString(nsStartOffset, ctx.startOffset)
                                ctx.commitDocument()
                                ctx.editor.caretModel.moveToOffset(nsStartOffset + presentable.length)
                            }
                        }
                )
            }
        }
    }
}

/** Text typed before the caret: the part of [text] (taken from the completion copy) before the dummy identifier. */
internal fun typedPrefix(text: String?): String =
    text?.substringBefore(CompletionUtilCore.DUMMY_IDENTIFIER_TRIMMED) ?: ""
