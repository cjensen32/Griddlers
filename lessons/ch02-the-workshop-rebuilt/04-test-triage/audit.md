# Test triage worklist

Every test in `src/test`, with a verdict. Work one file per assignment, top to bottom. Rule names match the headings and bullets in [keep-list.md](keep-list.md).

- **keep:** leave it as it is.
- **merge:** fold it into the named test and delete the rest.
- **cut:** delete it.
- **rename:** keep the body and change the name.
- **simplify:** keep the test and remove the part named in Why.

Suite today: 130 tests, 1165 lines. After every row below: about 82 tests and 690 lines.

**Coverage:** these cuts were measured in a scratch copy with all rows applied, and no class lost a line or a branch. The project total stays at LINE 210/211 (99.5%) and BRANCH 111/114 (97.4%). JaCoCo checks the floor class by class, so the number that matters is the lowest class: `CLIParser` branches at 24/26 (0.92). If your numbers ever drop below the floor, the assignment tells you what to do.

## CellTest

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| `everyCellAsciiStrIsNonBlank` | cut | The exact-glyph test already fails on a blank glyph. | covered better elsewhere |
| `noCellSharesAsciiStr` | cut | The exact-glyph test already fails on two equal glyphs. | covered better elsewhere |
| `everyCellCarriesExpectedAsciiStr` | rename | Keep it as the only test. The method is `glyph()` now, not "AsciiStr". Add `name = "{0} draws as {1}"`. | name says the outcome; set `name` |
| class `public` | simplify | Test classes and methods can be package-private. | anatomy |

Estimated after: 3 tests, ~15 lines; coverage impact: none (measured).

## CLIParserTest

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| **`ParsedArgsTests`** (whole class) | cut | It tests the record's generated constructor and accessors, which Java wrote, not you. | on a record, test only your own code |
| `constructorPreservesValues` | cut | As above. Its `@TempDir` is used only to build a path, never to touch a file. | on a record, test only your own code |
| **`ParseTests`** (the wrapper) | simplify | Once `ParsedArgsTests` is gone, it's the only group. Move its contents up into `CLIParserTest` and delete the wrapper and both `@DisplayName`s. | `@Nested` noise |
| `@TempDir private static Path DIR` | cut | Nothing reads it. It's a static field that JUnit writes. | shared static fixture |
| the commented-out `@CsvSource` | cut | Dead code between an annotation and its method. | anatomy |
| `flagsThrowOnInvalidValues` (9 rows) | rename | Every row hits a different `throw`. Keep them all. Rename it to say what happens, e.g. `parseRejectsInvalidArgumentsWithAMessage`. | name says the outcome |
| `argumentsWorkCorrectly` (5 rows) | rename | Every row is a different flag. "Works correctly" names no outcome. Try `parseReadsValidArguments`. | name says the outcome |
| class `public` | simplify | Package-private is enough. | anatomy |

Estimated after: 14 tests, ~87 lines; coverage impact: none (measured).

## GriddlerTest

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| all four `@Nested` classes | simplify | There are 27 short tests, and one group holds a single test. The `constructor…`, `getCell…`, and `setCell…` prefixes already group them. Flatten, and drop every `@DisplayName` and the `// 1.` comment. | `@Nested` noise |
| **ConstructionAndValidation** | | | |
| `constructorPreservesCellValues` | keep | The 5×4 rectangle is what tells rows from columns. | fixture can catch the bug |
| `constructorAcceptsSmallestGrid` | merge | Same 1×1 grid as `smallestGridSizeAndContent`. Keep one test named `constructorAcceptsOneByOneGrid`. | one behavior per test |
| `constructorRejectsNullRow` | keep | The only test of the first-row null check. | |
| `constructorRejectsEmptyRows` | merge | It fails at the same `row.isEmpty()` line as `constructorRejectsEmptyCellRow`. Keep the one with the empty middle row, as `constructorRejectsEmptyRow`. | several tests red for one reason |
| `constructorRejectsRaggedRows` | simplify | Keep both grids, since longer and shorter rows are different mistakes. Delete the `@DisplayName`: it says "Rectangular", and a rectangle is valid. | name and body disagree |
| `constructorRejectsNullCell` | keep | The only test of the null-cell check. | |
| `constructorRejectsEmptyCells` | rename | `new ArrayList<>(List.of())` is just `List.of()`. Name it `constructorRejectsNoRows`. | name says the outcome |
| `constructorRejectsEmptyCellRow` | keep | The one kept from the merge above. | |
| **DimensionsAndLookup** | | | |
| `getSizeReturnsGridDimension` | rename | It calls `getWidth()`, so name it `getWidthReturnsColumnCount`. | name and body disagree |
| `getCellsReturnsRowsWithExpectedSize` | cut | `constructorPreservesCellValues` compares every row whole, sizes included. | covered better elsewhere |
| `getCellReturnsValueAtRequestedCoordinates` | keep | `(3, 0)` against `(0, 3)` catches a row/column swap. | |
| `getCellRejectsInvalidCoordinates` (6 rows) | simplify | `20` proves nothing that `4` (the first index past the end) doesn't. Keep the 4 rows `0,-1`, `-1,0`, `0,4`, `4,0`. | one table, one behavior; boundary numbers |
| `smallestGridSizeAndContent` | merge | Into `constructorAcceptsOneByOneGrid`. Keep its `getCell` and `getWidth` asserts. | one behavior per test |
| **CellUpdates** | | | |
| `setCellChangesOnlyRequestedCell` | simplify | The whole-grid compare already includes the `getCell(2, 3)` check, so delete that first assert. | golden vs targeted |
| `setCellRejectsInvalidCoordinates` (6 rows) | simplify | Same 4 rows as `getCell`. | boundary numbers |
| `setCellRejectsNullCell` | keep | The only test of the null-value check. | |
| **DefensiveCopyingAndSnapshots** | | | |
| `modifyingReturnedCellsDoesNotChangeGrid` | simplify | The second `set` and its assert repeat the first. Keep one of each. | one behavior per test |

Estimated after: 20 tests, ~154 lines; coverage impact: none (measured).

## GutterTest

Read this first: the whole file stays green if `Gutter` copies only the outer list and shares the inner lists with the caller (a shallow copy). That was checked in the scratch copy. The `innerListMutationDoesNotLeak` row fixes it.

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| all four `@Nested` classes + every `@DisplayName` | simplify | About 9 tests remain, and each method name already says what its display name says. Flatten. | `@Nested` noise |
| field `expected` | rename | It's the gutter under test, not an expected value. Call it `gutter`, and put `assertEquals(expected, actual)` in that order. | name says the outcome |
| **Construction** | | | |
| `storesRowCluesWithSameValues` | merge | Same behavior as the column version. Make it one `storesCluesWithTheSameValues` with an `assertAll`. | one behavior per test |
| `storesColumnCluesWithSameValues` | merge | Into the test above. | one behavior per test |
| `acceptsEmptyOuterLists` | simplify | Use `new Gutter(List.of(), List.of())`. The non-empty `rowClues` half repeats the test above. | one behavior per test |
| `acceptsEmptyInnerLists` | keep | A blank row's clue is empty. It's a real case. | edge cases |
| `dropsNullInnerLists` | keep | The only test of the `subList != null` branch. | |
| `throwsWhenRowCluesNull` | merge | Both nulls fail in the same loop. Make it one `rejectsNullClueLists` with an `assertAll`. | several tests red for one reason |
| `throwsWhenColumnCluesNull` | merge | Into the test above. | several tests red for one reason |
| **DefensiveCopy** | | | |
| `outerListMutationDoesNotLeak` | keep | Fails if the outer list isn't copied. | |
| `innerListMutationDoesNotLeak` | simplify | Delete the two `.set(0, List.of(1, 1, 1, 1))` lines. They change the outer list, so the test passes even with a shallow copy. With only the inner `.set(0, 5)` left, it fails on a shallow copy. | what edit turns it red? |
| `storedListsAreNewInstances` | cut | `assertNotSame` checks how the copy is made, not what `Gutter` promises. The two leak tests check the promise. | promise, not how |
| **Immutability** | | | |
| `rowCluesOuterUnmodifiable` | merge | Removing the one `unmodifiableList` on the outer list turns both outer tests red. Make one `outerListsAreUnmodifiable` covering both accessors, with one `add` each. | several tests red for one reason |
| `columnCluesOuterUnmodifiable` | merge | Into the test above. | several tests red for one reason |
| `rowCluesInnerUnmodifiable` | merge | Same again for the inner lists: make one `innerListsAreUnmodifiable`. | several tests red for one reason |
| `columnCluesInnerUnmodifiable` | merge | Into the test above. | several tests red for one reason |
| **RecordContract** | | | |
| `equalCluesAreEqual` | cut | `equals` is generated by Java for a record. | on a record, test only your own code |
| `differentRowCluesNotEqual` | cut | Generated `equals`/`hashCode`. | on a record, test only your own code |
| `differentColumnCluesNotEqual` | cut | Generated `equals`/`hashCode`. | on a record, test only your own code |
| `equalGuttersHaveEqualHashCodes` | cut | Generated `hashCode`. | on a record, test only your own code |
| `notEqualToNullOrOtherType` | cut | It checks that `Object.class` isn't `Gutter.class`, which can't ever fail. | what edit turns it red? |
| `toStringIncludesComponents` | cut | Generated `toString`, and nothing prints a `Gutter`. | on a record, test only your own code |

Estimated after: 9 tests, ~120 lines; coverage impact: none (measured). JaCoCo doesn't count a record's generated methods.

## GriddlerEngineTest, part 1: cells and clues

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| class `public` | simplify | Package-private is enough. | anatomy |
| **CellConstruction** (wrapper + `@DisplayName`) | simplify | Flatten. The display name still says `nonRandomizeCells()`, a method that no longer exists. | `@Nested` noise |
| `nonRandomizeCellsAlternatesFillByRowAndColumn` (5 rows) | simplify | Sizes `7` and `11` add nothing. Keep `1`, `3`, and `4` (one, odd, even), and rename it to `alternatingCellsStartFilledAndAlternate`. | one table, one behavior |
| `randomizeCellIsDeterministicForSameSeed` (5 rows) | simplify | Seeds 999 and 789544275 expect the same grid, and 5 seeds prove one thing. Keep seeds `1` and `999`, and rename it to `randomizeCellsIsDecidedByTheSeed`. | one table, one behavior |
| `randomizeCellsReturnsSquareOfRequestedSize` (4 rows) | simplify | Keep sizes `1` and `5`. Swap the `assertEquals` arguments so `size` (the expected value) comes first. | anatomy |
| `zeroSizeCellsReturnEmptyLists` | simplify | It can't fail: size 0 has no inner lists to loop over, and the second block loops over the random output again. Replace the body with `assertEquals(List.of(), …)` for each method. | what edit turns it red? |
| `randomizeNeverProducesUnknownCells` (5 rows) | cut | The seed test pins every cell exactly, so an `UNKNOWN` already fails it. | covered better elsewhere |
| **ClueDerivation** (wrapper + `@DisplayName`) | simplify | Flatten. | `@Nested` noise |
| `SQUARE_GRIDDLER`, `NON_SQUARE_GRIDDLER`, `setUp` | cut | `static` fields reassigned in `@BeforeEach`. Move the grid into the test that uses it. | shared static fixture; test owns its scenario |
| `cluesDerivesRowAndColumnClues` (square) | cut | A near-copy of the non-square golden. The non-square one also catches a row/column swap. | golden: one per shape |
| `cluesDerivesRowAndColumnCluesForNonSquareGriddler` | keep | Build its grid inline, and rename it to `cluesDerivesRowAndColumnClues`. | test owns its scenario |
| `cluesDerivesLineClues` (11 rows) | simplify | Row 3 is an exact copy of row 2. `[F,F,E]` and `[E,F,F]` repeat what `[F,F,E,F]` and `[F,E,F,F]` already cover. That leaves 8 rows. Rename it to `deriveClueListCountsRunsOfFilledCells`. | one table, one behavior |

Estimated after: 17 tests (from 33); coverage impact: none (measured).

## GriddlerEngineTest, part 2: rendering

| Test (nested class / method) | Verdict | Why | Rule |
|---|---|---|---|
| the remaining 5 `@Nested` classes | simplify | After the merges below, each holds one test. Flatten, and drop the `@DisplayName`s. | `@Nested` noise |
| **Measurement** | | | |
| `testMeasureWidthCalculation` + `testMeasureXYCalculation` | merge | Same body and same method under test, with the arguments in a different order. Make one table (`name, gutter, expected`) as `measureSizesTheLayoutFromTheClues`. | one behavior per test; no `test` prefix |
| row "forces odd cellWidth" (`100`) | rename | 3 digits + 2 is already 5, so nothing is forced. The `10` row is the one that bumps 4 to 5. Rename the rows to say that. | name and body disagree |
| row "cellWidth = 7" (`1000`) | cut | Forces odd again, like the `10` row. | one table, one behavior |
| row "both x+y sides are filled" | cut | The longest-row and longest-column rows cover each side. | covered better elsewhere |
| **LanePadding** | | | |
| `testPaddingCases` (4 rows) | rename | All 4 rows are different cases. Drop the `test` prefix, e.g. `bottomAlignPadsCluesToTheLastLane`. | no `test` prefix |
| **HeaderRendering** | | | |
| `testTopCluesCases` (4 rows) | rename | Keep all rows. The 4th row reuses the 2nd row's name, but it tests the left-gutter indent. Name it that way. Drop the `test` prefix. | set `name`; name says the outcome |
| **BodyRendering** | | | |
| `testBodyCases` (3 rows) | rename | Keep all rows. The parameter is called `columnClues`, but they're row clues. Drop the `test` prefix. | name and body disagree |
| **FullRendering** | | | |
| `renderNonSquareGriddler`, 4×6 and 8×7 rows | cut | Near-copies of the 3×2 golden (same blank-gutter shape). The 8×7 row also builds its gutter with rows and columns swapped. | golden: one per shape |
| `renderNonSquareGriddler`, 3×2 row | simplify | Keep it as a plain `@Test`, since one row isn't a table. Its gutter is also swapped: `alternatingCells(3, 2)` is 2 rows by 3 columns, so use `new Gutter(blankGutter(2), blankGutter(3))`. | parameterized vs plain |
| `renderSquareGriddler` (4×4, 8×8) | cut | A square with blank clues shows nothing that the 3×2 golden doesn't, and it can't catch a row/column swap. | golden: one per shape; fixture can catch the bug |
| `drawExtraCases`, 1×1 row | simplify | The only golden that draws real clues through `clues()` and `render()`. Keep it as a plain `@Test` named for what it shows, e.g. `renderDrawsDerivedClues`. | parameterized vs plain |
| `drawExtraCases`, 2×2 blank row | cut | The same blank-gutter shape as the 3×2 golden. | golden: one per shape |
| `blankGutter` helper | simplify | Still used by the 3×2 test, so keep it. `new ArrayList<>(List.of())` is `new ArrayList<>()`. | helpers hide mechanics |

Estimated after: 19 tests (from 26); the whole file ends at 36 tests, ~310 lines; coverage impact: none (measured).
