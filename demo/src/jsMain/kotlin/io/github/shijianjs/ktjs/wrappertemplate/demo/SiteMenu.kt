package io.github.shijianjs.ktjs.wrappertemplate.demo

import io.github.shijianjs.ktjs.demo.nav.DemoMenu
import io.github.shijianjs.ktjs.demo.nav.Entry
import io.github.shijianjs.ktjs.demo.nav.Group
import io.github.shijianjs.ktjs.wrappertemplate.demo.page.api.ApiPage
import io.github.shijianjs.ktjs.wrappertemplate.demo.page.button.ButtonPage
import io.github.shijianjs.ktjs.wrappertemplate.demo.page.conventions.ConventionsPage
import io.github.shijianjs.ktjs.wrappertemplate.demo.page.overview.OverviewPage
import io.github.shijianjs.ktjs.dom.element.invoke

object SiteMenu {

    /** The Kotlin version this template ships with; the navbar shows it next to the title. */
    const val VERSION: String = "Kotlin/JS 2.4.21"

    /** The documentation site of this template. */
    const val DOCS_URL: String = "https://shijianjs.github.io/ktjs-wrapper-template/"

    /** Dokka reference assembled by pagesSite next to the demo. */
    const val API_URL: String = "https://shijianjs.github.io/ktjs-wrapper-template/api/"

    /** Source repository, linked from the navbar's link menu. */
    const val SOURCE_URL: String = "https://github.com/shijianjs/ktjs-wrapper-template"

    /** Group ids; `SiteTexts.groupTitles` is keyed by these. */
    object Groups {
        const val ELEMENT: String = "element"
        const val REFERENCE: String = "reference"
        const val START: String = "start"
    }

    /** Page ids; the router keys pages by them, `SiteTexts.pageTitles` is keyed by these. */
    object Pages {
        const val API: String = "api"
        const val BUTTON: String = "button"
        const val CONVENTIONS: String = "conventions"
        const val OVERVIEW: String = "overview"
    }

    /**
     * Groups are the drawer's sections; [icon] is an Iconify name drawn before the group title.
     *
     * A group with a single page is lifted to the top level by the layout, so `START` keeps its mark without
     * becoming a row that only exists to be opened again.
     */
    private val start: Group = Group(Groups.START, "lucide:sparkles")

    private val element: Group = Group(Groups.ELEMENT, "lucide:component")

    private val reference: Group = Group(Groups.REFERENCE, "lucide:book-open")

    /**
     * The site: one entry per page. Adding a page means one entry here and its titles in
     * [SiteTexts]; the sidebar, the breadcrumb and the router all derive from this list.
     */
    val menu: DemoMenu = DemoMenu(
        listOf(
            Entry(Pages.OVERVIEW, start) { OverviewPage.NAME() },
            Entry(Pages.BUTTON, element) { ButtonPage.NAME() },
            Entry(Pages.API, reference) { ApiPage.NAME() },
            Entry(Pages.CONVENTIONS, reference) { ConventionsPage.NAME() },
        ),
    )
}
