package io.github.shijianjs.ktjs.wrappertemplate.demo.page.button

import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.invoke
import io.github.shijianjs.ktjs.wrappertemplate.core.ButtonElement
import io.github.shijianjs.ktjs.wrappertemplate.core.createButton
import web.dom.clickEvent
import web.events.EventHandler
import web.events.addHandler

/**
 * The one thing the wrapper exists for: a `<vaadin-button>` built from Kotlin.
 *
 * The buttons are Lumo's own — no padding, colour or radius is set here, because the component's default
 * appearance is the answer. The page only shows what the wrapper maps: `textContent` for the label and
 * `disabled` for the state.
 *
 * The demo keeps its own click count and rebuilds the three labels from it, so a language switch never
 * has to know what the reader has clicked.
 */
internal class ButtonPage : DemoPage() {

    private val counter: ButtonElement = createButton("")

    private val toggler: ButtonElement = createButton("")

    private val status = Readout.NAME { show() }

    private var clicks = 0

    init {
        val section = SectionBlock.NAME { show() }
        buttonTexts.bind(section.heading) { textContent = it.demoHeading }
        buttonTexts.bind(section.hint) { textContent = it.demoHint }

        counter.clickEvent.addHandler(EventHandler {
            clicks += 1
            writeLabels()
        })
        toggler.clickEvent.addHandler(EventHandler {
            counter.disabled = !counter.disabled
            writeLabels()
        })

        section.body.append(ExampleBox.NAME { add(Row.NAME { add(counter, toggler) }, status.root) })
        body.append(section.root)
        writeLabels()
        buttonTexts {
            val copy = it
            setTitle(copy.title)
            setSummary(copy.summary)
            writeLabels()
        }
    }

    /** Labels follow the click count and the disabled flag, so they are derived, never accumulated. */
    private fun writeLabels() {
        counter.textContent = when (clicks) {
            0 -> buttonTexts.current.clickMe
            1 -> buttonTexts.current.clickedOnce
            else -> buttonTexts.current.clickedTimes(clicks)
        }
        toggler.textContent = if (counter.disabled) buttonTexts.current.enableOther else buttonTexts.current.disableOther
        status.set("${buttonTexts.current.statusPrefix}: $clicks")
    }

    companion object : ButtonPageDefaultReference() {
        private val english: ButtonTexts = ButtonTexts(
            i18nLang = Langs.EN,
            title = "The wrapped element",
            summary = "Both buttons are <vaadin-button>, created by ktjs-wrapper-template-core.",
            demoHeading = "Created by Kotlin",
            demoHint = "One button counts its own clicks, the other flips the first one's mapped `disabled` " +
                "property. Labels derive from that state instead of accumulating text.",
            clickMe = "Click me",
            clickedOnce = "Clicked once",
            clickedTimes = { clicks -> "Clicked $clicks times" },
            disableOther = "Disable the other button",
            enableOther = "Enable the other button",
            statusPrefix = "Clicks",
        )
        private val chinese: ButtonTexts = ButtonTexts(
            i18nLang = Langs.ZH_HANS,
            title = "被封装出来的元素",
            summary = "两个按钮都是 ktjs-wrapper-template-core 创建的 <vaadin-button>。",
            demoHeading = "由 Kotlin 创建",
            demoHint = "一个按钮累计自己的点击次数，另一个翻转第一个按钮映射过来的 `disabled` 属性。" +
                "标签文本由状态推导，而不是一层层往上拼。",
            clickMe = "点我",
            clickedOnce = "已点一次",
            clickedTimes = { clicks -> "已点 $clicks 次" },
            disableOther = "禁用另一个按钮",
            enableOther = "启用另一个按钮",
            statusPrefix = "点击次数",
        )
        private val buttonTexts: Translations<ButtonTexts> = Translations(english, chinese)
    }
}
