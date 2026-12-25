# Task 3: Thread-Safe Telemetry Hub

## What I did

I counted the readings in the six gateway files in starter/data/2026-11-21.
A reading is a line starting with BMC-.
Each file was counted by a separate thread, so six threads ran at the same time.
Counting with one thread gave the correct total: 11615

## Broken version

In BrokenCounter.java, all six threads updated one normal int counter.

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

## Fixed version

In FixedCounter.java, I used AtomicInteger for the total and ConcurrentHashMap with merge for the per-cooler counts.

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

## Explanation

With a normal int, total++ looks like one step but it is actually three steps: read, add one, and write back. When six threads do this at the same time, two threads can read the same value before either writes back. Both then add one and write back the same result, so one count is lost. This race condition happened many times, which is why every broken run gave a different total below 11615. AtomicInteger helps because incrementAndGet performs the read, add, and write as one indivisible operation. No other thread can interrupt it in the middle, so no counts are lost. That is why the fixed version gave exactly 11615 in all ten runs.

## How to run

javac BrokenCounter.java FixedCounter.java
java BrokenCounter
java FixedCounter
