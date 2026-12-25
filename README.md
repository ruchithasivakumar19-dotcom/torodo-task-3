# Torodo Task 3: Counting Readings With Threads

## What I did

I counted the readings in the six gateway files in starter/data/2026-11-21.
A reading is a line starting with BMC-.
Each file was counted by a separate thread, so six threads ran at the same time.

## Correct total

Counting with one thread gave the correct total: 11615

## Broken version

In BrokenCounter.java, all six threads updated one normal int counter using total++.

Output of 10 runs:

Broken run 1: 9418
Broken run 2: 5330
Broken run 3: 2647
Broken run 4: 3211
Broken run 5: 3255
Broken run 6: 3542
Broken run 7: 4410
Broken run 8: 3753
Broken run 9: 5106
Broken run 10: 4431

The total changed every run and was always less than 11615.

## Why it was wrong

total++ is not one step. It reads the value, adds one, and writes it back.
Two threads can read the same value, both add one, and both write back the same result.
One count is lost. This is called a race condition.

## Fixed version

In FixedCounter.java, I used AtomicInteger for the total and ConcurrentHashMap with merge for the per-cooler counts.
These make each update indivisible, so no counts are lost.

Output of 10 runs:

Fixed run 1: 11615
Fixed run 2: 11615
Fixed run 3: 11615
Fixed run 4: 11615
Fixed run 5: 11615
Fixed run 6: 11615
Fixed run 7: 11615
Fixed run 8: 11615
Fixed run 9: 11615
Fixed run 10: 11615

## Per-cooler counts

BMC-01: 490
BMC-02: 482
BMC-03: 486
BMC-04: 485
BMC-05: 495
BMC-06: 488
BMC-07: 489
BMC-08: 481
BMC-09: 477
BMC-10: 486
BMC-11: 478
BMC-12: 474
BMC-13: 494
BMC-14: 483
BMC-15: 482
BMC-16: 496
BMC-17: 473
BMC-18: 474
BMC-19: 490
BMC-20: 471
BMC-21: 476
BMC-22: 469
BMC-23: 471
BMC-24: 455
BMC-7: 1

## Conclusion

A normal int is not safe for counting from multiple threads.
AtomicInteger and ConcurrentHashMap fix the race condition, so the fixed version gives exactly 11615 every run.

## How to run

javac BrokenCounter.java FixedCounter.java
java BrokenCounter
java FixedCounter
