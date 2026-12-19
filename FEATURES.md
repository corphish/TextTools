# Features
All features shown here were recorded in the `Multiple Option`. UI will slightly vary depending on the variant, but all the functionality and its UX will remain the same.

### Text unsaved numbers in WhatsApp
Often we find ourselves needing to text/send file/share location to someone for temporary purposes (if you ask me, I face this a lot in situations where I go to a printing centre where they ask me to share the file that I want to print over WhatsApp, so I have to save their contact, refresh my WhatsApp contact list and then send them). Having a context menu option to directly open a WhatsApp chat from their phone number would save a lot of time and keep your phonebook clean, right?

![WhatsApp Example 1](assets/wup_1.gif)
![WhatsApp Example 2](assets/wup_2.gif)

### Evaluate mathematical expressions inline
We may often find ourselves to mathematically calculate something while texting someone (probably while making plans). Having an option to perform math calculations in line without needing to open calculator could save time.

Works on both editable and non-editable text. The result is shown in Text Actions with a preview, where it can always be copied. If the selected text is editable, it can also be applied, either replacing the expression or appended to it (`expression = result`). The choice can be remembered (or set in Settings), after which results on editable text are applied instantly without showing Text Actions.

![Eval Example](assets/eval.gif)

### Text Transformation
Transform selected text with various formatting options. Supported transformations include:
* Case conversion: Change text to upper case, lower case, title case, or random case.
* Text wrapping: Wrap the selection with single or double quotes, parentheses, brackets, or custom character sequences.
* Sorting: Sort lines of text alphabetically.
* Line management: Add line numbers, remove empty lines, or reverse the order of lines.
* Word manipulation: Reverse words or reverse each character within words.
* Cleaning: Remove white spaces, line breaks, or duplicate words and lines.
* Decorative styles: Apply Unicode-based styles such as bold, italic, monospace, or script fonts.
* Additions: Repeat the text, add a prefix/suffix, or prepend/append text to every line.

The eye button switches between the original text and a preview of the result before it is applied or copied.

### Text Analysis
Get comprehensive statistics and insights for any selected text. The analysis includes:
* Basic counts: Characters, letters, digits, spaces, and symbols.
* Linguistic data: Word count and word frequency analysis.
* Pattern extraction: Identification of emails, phone numbers, URLs, dates, and times.
* Advanced detection: Identification of IP addresses, currency values, binary or hexadecimal strings, and JSON blocks.
* Structural analysis: Detection of the longest palindrome, longest repeated substring, and longest increasing subsequence.

https://github.com/user-attachments/assets/25fdf3ac-a31d-4142-aed3-8bcebc3dafea

### Save Text
Directly save the selected text for future reference as a standard text file on your device. This streamlines the process of capturing snippets of information from any application.

https://github.com/user-attachments/assets/8eadb102-a2f0-4cc6-ab3d-ada103229f52

### Find and Replace
Perform search and replace operations within the selected block of text. This feature supports case-sensitive or case-insensitive matching, whole word matching, and regular expressions. With regex on, the replacement can use capture groups (`$1`, `${name}`), invalid patterns are reported inline. You can replace individual occurrences or all instances at once, including replacing with nothing to remove them. It provides a convenient way to perform batch edits on text selection before applying it back to the original field. It also works on non-editable text, where the result can be copied. You can save the current find, replacement and options as a named filter and tap it later to fill everything in again, and recent replacements are remembered so you can reuse or save them (both can be turned off or deleted in Settings, and stay on the device).

https://github.com/user-attachments/assets/6d31ec98-5cb6-4f90-aa74-e16b988709f0

### Number Analysis
Specifically designed for numeric selections, this feature provides detailed mathematical properties of a number. It includes:
* Transformations: Square, cube, square root, and logarithmic values.
* Digit properties: Sum of digits, product of digits, and digital root.
* Number theory: Primality testing, prime factors, and divisors.
* Representations: Conversion to words, ordinals, and Roman numerals.
* Base conversion: View the number in binary, octal, hexadecimal, and other bases.

https://github.com/user-attachments/assets/e5f537d5-d59d-4401-afc7-0ae3bf610fe0

### Text Template
Create and apply custom templates where the selected text acts as a dynamic parameter. You can define templates for frequent tasks, such as generating search URLs or formatted messages. Templates support automatic URL encoding for safe parameter insertion when the output is intended for web use. When applying a template, each one shows a preview of its output for the selected text.

https://github.com/user-attachments/assets/28f3e7bb-d42e-4330-b375-17b481b0d736

### Text Actions
Identify and act upon specific entities found within the selected text. The system automatically detects data types like email addresses, phone numbers, physical addresses, and flight numbers, offering relevant actions such as sending an email, dialing a number, opening maps, or tracking a flight status. A preview of the text being acted on is shown alongside the actions.
