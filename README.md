# Spreadsheet – Software Engineering (EETAC 300093)

Console spreadsheet: load/save in S2V format, set and view cell content and values,
show the sheet as a table, and formulas with cell references, functions
(SUM, MIN, MAX, AVERAGE), ranges, cycle detection and automatic recomputation.
Formulas are parsed with our own Shunting Yard parser (`spreadsheet.formula.ShuntingYardParser`).

Run `spreadsheet.Main`. Tests: `mvn test`.
