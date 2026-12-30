# File Docs for WebStorm

**Every API and piece of syntax in the file you have open, documented next to your code.**

File Docs scans the JavaScript or TypeScript file in the editor, lists what it uses, and shows the full reference page for each item, with examples and the theory behind it. No searching, no browser tabs.

![File Docs beside the editor, showing the docs of useState](docs/overview.png)

## Features

- **The whole file at a glance.** APIs are grouped by where they come from: JavaScript, Web APIs, Node.js, React, npm packages and your own project.
- **Search all docs.** Forgot how something is written? Look it up without leaving the keyboard: JavaScript, TypeScript, CSS, Web APIs, Node.js, React and the packages in your `package.json`.
- **Code while you type.** Type `day`, `alert` or `sort` in your code and pick a ready piece of code from the completion list. Almost 700 of them, offline.
- **Follows your caret.** Put the caret on `useState`, `map` or `instanceof` and its page opens.
- **Language syntax too.** `async function`, `instanceof`, `yield`, `?.`, `...`, destructuring, generics, `keyof` and more.
- **Matches your versions.** Node.js, React and package docs follow the major version installed in the project when DevDocs has it.
- **Works offline** for every page you have opened before.
- **Fits the IDE.** Uses your theme, fonts and code colours. In a wide tool window the list moves to the left.

### Reference and Theory

Each item has up to two tabs. **Reference** answers *how do I use it?*: syntax, parameters, return value, examples. **Theory** answers *why does it work like that?* with an article about the concept underneath. For `instanceof` that is the prototype chain; for `async function` it is promises and the event loop.

| Reference | Theory |
| --- | --- |
| ![Reference tab for async function](docs/reference.png) | ![Theory tab for instanceof](docs/theory.png) |

### Search

Press **Alt+Shift+Q** and type a name. Insert an example straight into your code.

<img src="docs/search.png" width="470" alt="Searching all docs for reduce">

### Ready pieces of code

Do not know the name either? Type what you need. Almost 700 snippets cover everyday tasks: dates, text, arrays, forms, fetch, TypeScript, HTML, CSS, React, Next.js, Express, Prisma, SQL, tests, Git and more. They come with the plugin, so they need no network and no AI. Keywords work in English and Vietnamese; the titles are in Vietnamese.

**In the editor**, from three letters on:

![Typing day in a function offers ways to format a date](docs/typing.png)

- At the start of a line you get the whole snippet. In the middle of an expression, such as `const x = day`, only the value.
- Your own variables and functions always come first, and JavaScript files are not offered TypeScript syntax.

**In the search field** (Alt+Shift+Q), under **Mẫu code**, with similar snippets on the same page. Enter shows the code, Enter again inserts it:

<img src="docs/snippets.png" width="470" alt="Searching for month lists snippets for dates">

### Wide layout and light theme

![The list on the left and the docs of Array.map on the right, in a light theme](docs/wide-light.png)

### Vietnamese translation (optional)

**Dịch tiếng Việt** at the top of a page translates it into Vietnamese with Google Gemini, through the [Antigravity CLI](https://antigravity.google/docs/cli/headless/) (`agy`) installed on your computer. Run `agy` once to sign in with your Google account. Code and API names stay as they are, and the result is saved, so a page is translated only once.

<img src="docs/vietnamese.png" width="470" alt="The page of async function in Vietnamese">

- Nothing is translated until you click, because it counts towards your own Gemini usage limit. It uses the Gemini Helium model.
- Only public docs are sent. The docs of your own code and package READMEs never are.
- These are machine translations. Switch back to English when something reads oddly.
- Vietnamese is the only language for now.

## Install

Needs **WebStorm 2026.3** or later.

1. Download `file-docs-<version>.zip` from the [latest release](../../releases/latest). Do not unzip it.
2. In WebStorm open **Settings | Plugins**, click the gear icon and choose **Install Plugin from Disk…**
3. Pick the zip and restart if asked.
4. Open a JavaScript or TypeScript file and click **File Docs** in the right sidebar.

## Use

| To | Do this |
| --- | --- |
| See the docs of something | Put the caret on it, or click it in the list |
| Jump to its first use in the file | Double-click it, or press Enter |
| Look up anything, even if the file does not use it yet | Press **Alt+Shift+Q** and type a name, e.g. `reduce` or `switch`. Enter opens the first match, the arrow keys move through the rest |
| Go back and forward, or open the page in a browser | Use the buttons in the title bar |
| Stop following the caret | Switch off **Follow Caret** in the title bar |
| Use an example | Hover over it and click **Insert** to put it at the caret, or **Copy** |
| Insert a snippet | Type three letters or more in the editor and choose it with Enter or Tab, or double-click it in the search results |

## Where the docs come from

| Item | Source |
| --- | --- |
| JavaScript, Web APIs, Node.js, React, TypeScript | [DevDocs](https://devdocs.io) |
| About 50 npm packages, such as lodash, axios, express, rxjs, vue, next, jest and vitest | DevDocs ([full list](src/main/resources/filedocs/libraries.json)) |
| Other packages | JSDoc and the README of the package |
| Your own functions and classes | Their JSDoc |
| Theory | MDN guides, React Learn, package guides and module introductions |

## Privacy

The plugin has no analytics. It downloads pages from `devdocs.io`, `documents.devdocs.io` and `developer.mozilla.org`, and images from the hosts the docs name, so those servers see which pages you open. Your code is never sent anywhere. The optional translation sends the text of public docs to Google. Pages and translations are kept in the IDE system directory under `filedocs`.

## Known limits

- Tested on Windows only. Reports from macOS and Linux are welcome.
- Very basic syntax such as `if`, `return` and `+` is left out on purpose.
- Snippets for zod, Next.js, Prisma, React Router, TanStack Query and some other libraries were not checked against the real packages.
- Snippets do not add their `import` lines; the page of a React snippet names what to import.
- Some items have no Theory tab, for example lodash functions and most TypeScript syntax.
- For some DOM members the theory is general background rather than about that member.

Found a wrong or missing page? Please [open an issue](../../issues) with the line of code.

## Build

Needs JDK 25.

```sh
./gradlew test buildPlugin
```

The zip lands in `build/distributions`. The build downloads WebStorm 2026.3; to use an installed one, add `-PwebstormPath=/path/to/WebStorm`. `./gradlew runIde` starts a separate WebStorm with the plugin loaded.

## Licence

The code is under the [MIT License](LICENSE).

The docs are not part of this repository and keep their own licences, shown at the end of each page (MDN: CC BY-SA, React: CC BY, Node.js: MIT). MDN guides are shortened: navigation and live samples are left out. The text visible in the screenshots is by Mozilla Contributors ([CC BY-SA 2.5](https://creativecommons.org/licenses/by-sa/2.5/)) and the React team ([CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)); the Vietnamese one is a machine translation.

File Docs is an independent project, not affiliated with JetBrains, DevDocs, Mozilla or Google.
