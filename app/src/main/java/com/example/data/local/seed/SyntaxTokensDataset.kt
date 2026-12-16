package com.example.data.local.seed

import com.example.data.local.entity.TermEntity

object SyntaxTokensDataset {

    val terms: List<TermEntity> = listOf(
        TermEntity(
            id = "tok_async_await",
            name = "async / await",
            normalizedName = "async await promise future non-blocking concurrency syntax coroutine",
            category = "Language Syntax",
            partOfSpeech = "Keyword Pair • Concurrency",
            domain = "Software Engineering",
            shortDefinition = "Syntactic sugar that allows writing asynchronous, promise-based code that looks and behaves like synchronous sequential code.",
            fullExplanation = "Introduced to eliminate callback chaining and nested promises. An 'async' function returns a Promise/Deferred, and the 'await' keyword pauses the execution of the async function until the promise settles, without blocking the runtime's underlying main thread or event loop.",
            contextNote = "Available in JavaScript/TypeScript, Python, C#, Rust, and Kotlin (via suspend).",
            codeSnippet = "async function loadTechTerm(id) {\n  try {\n    const res = await fetch('/api/terms/' + id);\n    const term = await res.json();\n    return term;\n  } catch (err) {\n    console.error('Failed to load term', err);\n  }\n}",
            codeLanguage = "javascript",
            usageNotes = "Always wrap 'await' expressions in try/catch blocks to gracefully handle rejected promises or network timeouts.",
            relatedTerms = "Asynchronous, Promise, Event Loop",
            sourceCitation = "Kaggle / Hugging Face Code Token Lexicon & ECMA-262",
            datasetSource = "Syntax Tokens"
        ),
        TermEntity(
            id = "tok_defer",
            name = "defer",
            normalizedName = "defer cleanup resource management golang swift scope exit finalize",
            category = "Language Syntax",
            partOfSpeech = "Keyword • Control Flow",
            domain = "Software Engineering",
            shortDefinition = "A control flow keyword that schedules a statement or closure to be executed immediately after the surrounding function returns.",
            fullExplanation = "Popularized by Go and Swift. 'defer' guarantees that resource cleanup (such as closing file descriptors, unlocking mutexes, or closing database sockets) runs reliably regardless of how the function exits—whether by normal return, early return, or error.",
            contextNote = "Deferred calls execute in Last-In-First-Out (LIFO) order.",
            codeSnippet = "// Go Defer Cleanup\nfile, err := os.Open(\"tech_dataset.csv\")\nif err != nil { return err }\ndefer file.Close() // Guaranteed to close when function returns",
            codeLanguage = "go",
            usageNotes = "Avoid calling defer inside tight loops, as deferred calls accumulate on the stack until the enclosing function returns.",
            relatedTerms = "Go, Concurrency, Resource Management",
            sourceCitation = "Kaggle / Hugging Face Code Token Lexicon & Go Specification",
            datasetSource = "Syntax Tokens"
        ),
        TermEntity(
            id = "tok_destructuring",
            name = "Destructuring",
            normalizedName = "destructuring pattern matching unpack array object extraction syntax",
            category = "Language Syntax",
            partOfSpeech = "Noun • Syntactic Construct",
            domain = "Software Engineering",
            shortDefinition = "A special syntax that allows unpacking properties from objects or values from arrays directly into distinct variables.",
            fullExplanation = "Destructuring provides concise variable assignment without repeated index or property accessors. It supports default values, renaming variables during assignment, and nested object unpacking. First-class in JavaScript, TypeScript, Python (tuple unpacking), and Rust.",
            contextNote = "Fundamental to React's useState hook syntax: const [state, setState] = useState().",
            codeSnippet = "// Object and Array Destructuring in JS\nconst term = { id: \"t1\", title: \"React\", stars: 220000 };\nconst { title, stars: starCount } = term;\n\nconst [firstSkill, ...otherSkills] = [\"Kotlin\", \"Compose\", \"Room\"];",
            codeLanguage = "javascript",
            usageNotes = "Provide default fallback values during destructuring (e.g. { timeout = 5000 }) to guard against undefined properties.",
            relatedTerms = "JavaScript, TypeScript, React",
            sourceCitation = "Kaggle / Hugging Face Code Token Lexicon & ECMAScript Standard",
            datasetSource = "Syntax Tokens"
        ),
        TermEntity(
            id = "tok_optional_chaining",
            name = "Optional Chaining (?.)",
            normalizedName = "optional chaining safe navigation null safe undefined operator elvis",
            category = "Language Syntax",
            partOfSpeech = "Operator • Safe Navigation",
            domain = "Software Engineering",
            shortDefinition = "An operator that permits reading the value of a property located deep within a chain of connected objects without validating each reference.",
            fullExplanation = "The optional chaining operator (?.) short-circuits the evaluation and returns undefined/null immediately if the reference before the operator is null or undefined, completely preventing 'Cannot read properties of null/undefined' runtime crashes.",
            contextNote = "In Kotlin/Swift: called the Safe Call operator (?.). Often paired with Nullish Coalescing (??) or the Elvis operator (?:).",
            codeSnippet = "// JavaScript Optional Chaining\nconst authorCity = user?.profile?.address?.city ?? 'Unknown City';\n// Kotlin equivalent:\nval authorCity = user?.profile?.address?.city ?: \"Unknown City\"",
            codeLanguage = "javascript",
            usageNotes = "Do not overuse optional chaining everywhere; if a property is required by the API contract, let missing data fail early rather than masking corrupt state.",
            relatedTerms = "Null Safety, JavaScript, TypeScript, Kotlin",
            sourceCitation = "Kaggle / Hugging Face Code Token Lexicon & TC39 Stage 4 Proposal",
            datasetSource = "Syntax Tokens"
        ),
        TermEntity(
            id = "tok_pattern_matching",
            name = "Pattern Matching",
            normalizedName = "pattern matching match when switch algebraic data types rust kotlin",
            category = "Language Syntax",
            partOfSpeech = "Noun • Language Feature",
            domain = "Software Engineering",
            shortDefinition = "A mechanism for checking a value against a pattern and deconstructing it into its constituent parts based on match criteria.",
            fullExplanation = "Far more powerful than traditional C-style switch statements. Pattern matching can inspect data types, unpack object properties, evaluate boolean guards, and check ranges. Languages like Rust, Kotlin ('when'), Swift, and modern Python (3.10+ 'match') enforce exhaustive matching, guaranteeing all enum or sealed class cases are handled.",
            contextNote = "In Kotlin: realized through 'when' expressions over sealed interfaces.",
            codeSnippet = "// Rust Exhaustive Pattern Matching\nmatch network_status {\n    Status::Connected(ip) => println!(\"Connected to {}\", ip),\n    Status::Connecting => println!(\"Establishing link...\"),\n    Status::Disconnected => println!(\"Offline\"),\n}",
            codeLanguage = "rust",
            usageNotes = "Always leverage compiler exhaustiveness checks on sealed hierarchies to catch missing case branches automatically when you add new enum variants.",
            relatedTerms = "Rust, Kotlin, Struct, Algorithmic Technique",
            sourceCitation = "Kaggle / Hugging Face Code Token Lexicon & Rust Reference",
            datasetSource = "Syntax Tokens"
        )
    )
}
