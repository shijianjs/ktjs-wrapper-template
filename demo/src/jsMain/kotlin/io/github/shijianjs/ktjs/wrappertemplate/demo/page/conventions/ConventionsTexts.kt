package io.github.shijianjs.ktjs.wrappertemplate.demo.page.conventions

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class ConventionsTexts(
    override val i18nLang: Lang,
    val title: String,
    val summary: String,
    val heading: String,
    val hint: String,
    val lines: List<String>,
) : Localized
