package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.seed.GitHubLibrariesDataset
import com.example.data.local.seed.InitialTechTerms
import com.example.data.local.seed.StackOverflowDataset
import com.example.data.local.seed.SyntaxTokensDataset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Dev Dictionary", appName)
    }

    @Test
    fun `verify initial dataset contains requested core tech terms`() {
        val names = InitialTechTerms.terms.map { it.name.lowercase() }
        assertTrue("Contains code", names.contains("code"))
        assertTrue("Contains npm", names.contains("npm"))
        assertTrue("Contains console", names.contains("console"))
        assertTrue("Contains react", names.contains("react"))
        assertTrue("Contains html", names.contains("html"))
    }

    @Test
    fun `verify dictionary spans from A to Z`() {
        val firstLetters = InitialTechTerms.terms.map { it.name.first().uppercaseChar() }.toSet()
        assertTrue("Has A", firstLetters.contains('A'))
        assertTrue("Has B", firstLetters.contains('B'))
        assertTrue("Has C", firstLetters.contains('C'))
        assertTrue("Has D", firstLetters.contains('D'))
        assertTrue("Has E", firstLetters.contains('E'))
        assertTrue("Has F", firstLetters.contains('F'))
        assertTrue("Has G", firstLetters.contains('G'))
        assertTrue("Has H", firstLetters.contains('H'))
        assertTrue("Has I", firstLetters.contains('I'))
        assertTrue("Has J", firstLetters.contains('J'))
        assertTrue("Has K", firstLetters.contains('K'))
        assertTrue("Has L", firstLetters.contains('L'))
        assertTrue("Has M", firstLetters.contains('M'))
        assertTrue("Has N", firstLetters.contains('N'))
        assertTrue("Has O", firstLetters.contains('O'))
        assertTrue("Has P", firstLetters.contains('P'))
        assertTrue("Has Q", firstLetters.contains('Q'))
        assertTrue("Has R", firstLetters.contains('R'))
        assertTrue("Has S", firstLetters.contains('S'))
        assertTrue("Has T", firstLetters.contains('T'))
        assertTrue("Has U", firstLetters.contains('U'))
        assertTrue("Has V", firstLetters.contains('V'))
        assertTrue("Has W", firstLetters.contains('W'))
        assertTrue("Has X", firstLetters.contains('X'))
        assertTrue("Has Y", firstLetters.contains('Y'))
        assertTrue("Has Z", firstLetters.contains('Z'))
    }

    @Test
    fun `verify StackOverflow open dataset contains technologies with question count badges`() {
        val soTerms = StackOverflowDataset.terms
        assertTrue("StackOverflow dataset is populated", soTerms.isNotEmpty())
        val names = soTerms.map { it.name.lowercase() }
        assertTrue("Contains Python", names.contains("python"))
        assertTrue("Contains JavaScript", names.contains("javascript"))
        assertTrue("Contains Rust", names.contains("rust"))
        assertTrue("Contains PostgreSQL", names.contains("postgresql"))

        val pythonTerm = soTerms.first { it.name == "Python" }
        assertEquals("StackOverflow", pythonTerm.datasetSource)
        assertNotNull(pythonTerm.popularityBadge)
    }

    @Test
    fun `verify GitHub open source libraries dataset contains top repositories`() {
        val ghTerms = GitHubLibrariesDataset.terms
        assertTrue("GitHub dataset is populated", ghTerms.isNotEmpty())
        val names = ghTerms.map { it.name.lowercase() }
        assertTrue("Contains Axios", names.contains("axios"))
        assertTrue("Contains Tailwind CSS", names.contains("tailwind css"))
        assertTrue("Contains Prisma", names.contains("prisma"))
        assertTrue("Contains Retrofit", names.contains("retrofit"))
        assertTrue("Contains Transformers", names.any { it.contains("transformers") })

        val axiosTerm = ghTerms.first { it.name == "Axios" }
        assertEquals("GitHub", axiosTerm.datasetSource)
        assertTrue("Has stars badge", axiosTerm.popularityBadge?.contains("Stars") == true)
    }

    @Test
    fun `verify Syntax tokens dataset contains language grammar tokens`() {
        val synTerms = SyntaxTokensDataset.terms
        assertTrue("Syntax tokens populated", synTerms.isNotEmpty())
        val names = synTerms.map { it.name.lowercase() }
        assertTrue("Contains async / await", names.any { it.contains("async") })
        assertTrue("Contains defer", names.contains("defer"))
        assertTrue("Contains destructuring", names.contains("destructuring"))
    }
}
