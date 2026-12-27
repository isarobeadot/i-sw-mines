# ![I-SW Mines](src/main/resources/inaki/sw/mines/icon/isw-mines-96.png) I-SW Mines

The old minesweeper game, for Linux and Windows.

## Import statistics

Close the game and run this command from the directory that holds your current
`statistics.json`. Pass the path to a copy of the file from another installation.

```sh
java -jar mines.jar --import-statistics /path/to/backup/statistics.json
```

Use the name of your executable JAR in place of `mines.jar`. The command prints
the number of wins added and exits. It keeps the local entry when two wins
have the same timestamp. You can import the same file again without adding
duplicates. A missing local history is created on the first non-empty import.
