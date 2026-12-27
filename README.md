# B16: Live Sales Analytics with Dynamic Range Queries

A Java Swing dashboard for daily sales. It answers range-total questions, supports corrections and new days, and compares four methods: brute force, prefix sum, Fenwick tree and Segment tree.

## Run

Requires JDK 25. In VS Code, open `src/gui/MainWindow.java` and press Ctrl+F5.

From a terminal in the project folder:

    javac -encoding UTF-8 -d out src/core/*.java src/data/*.java src/gui/*.java
    java -cp out gui.MainWindow

## Test

    java -cp out core.RangeSumStructures
    java -cp out data.BenchMark 100000

The first command checks the example from the topic and 10,000 random operations. The second replays 100,000 operations per workload and stops with an error if any result is wrong.

## Structure

- `src/core`: the shared interface, the four data structures and the correctness test
- `src/data`: the sales data generator and the benchmark
- `src/gui`: the main window, the sales chart and the cost chart

## Members

- Huynh Ngoc Doanh
- Nguyen Pham Nhat Minh