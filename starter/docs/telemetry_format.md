# Cooler telemetry file format

**Dhenugiri Milk Producers' Co-operative (fictional)** — cold-chain operations

Each village centre has a **bulk milk cooler** (BMC): a steel tank with a compressor that chills fresh milk to 4 °C or below. Every cooler sends one reading every **2 minutes**. Four coolers share one **gateway** (a small radio box), and each gateway uploads one file per day.

## Folder layout

```
data/2026-11-21/gw-1.csv   coolers BMC-01 to BMC-04
data/2026-11-21/gw-2.csv   coolers BMC-05 to BMC-08
data/2026-11-21/gw-3.csv   coolers BMC-09 to BMC-12
data/2026-11-21/gw-4.csv   coolers BMC-13 to BMC-16
data/2026-11-21/gw-5.csv   coolers BMC-17 to BMC-20
data/2026-11-21/gw-6.csv   coolers BMC-21 to BMC-24
```

Readings cover 05:00 to 21:00 India time (IST, UTC+05:30).

**Known field facts for 21 November:**
- On 21 November the technician moved **BMC-09** from gateway 3 to gateway 4 around 13:00, so its readings are in **two files**.
- Gateway 5 runs newer firmware that writes times in **UTC** (ending in `Z`). After a firmware hiccup it also re-sent some readings with the **India-time** form. Same moment, different text.
- **BMC-21** is an older model. It writes the time as **epoch seconds** and the temperature in **Fahrenheit**.
- Gateways re-send readings when the radio link drops. A file can contain the same reading twice, and readings are not always in time order.

## Line format

One header line, then one reading per line:

```
cooler_id,ts,temp,unit,volume_l,compressor,power
BMC-07,2026-11-21T10:02:00+05:30,4.6,C,1204,ON,GRID
BMC-17,2026-11-20T23:32:00Z,3.5,C,267,ON,GRID
BMC-21,1795217400,38.7,F,383,ON,GRID
```

A line is **valid** only if all of these are true. Spaces around a value may be ignored.

| # | Column | Rule |
| --- | --- | --- |
| 1 | (whole line) | Exactly 7 comma-separated columns. A trailing comma makes an 8th, empty column, so the line is invalid. |
| 2 | `cooler_id` | `BMC-` followed by exactly two digits. |
| 3 | `ts` | Either ISO-8601 date and time with seconds and an offset — `2026-11-21T10:02:00+05:30` or `2026-11-20T23:32:00Z` — or whole **epoch seconds** (digits only, seconds since 1970-01-01T00:00:00Z). |
| 4 | `temp` | A number with at most one decimal place, optionally starting with `-`. Examples: `4`, `4.6`, `-0.3`, `38.7`. |
| 5 | `unit` | `C` or `F`. For `F`, convert: °C = (°F − 32) × 5 ÷ 9, **rounded half up to one decimal place**. |
| 6 | (temperature) | After conversion, between −5.0 °C and 60.0 °C inclusive. Anything else is a sensor fault. |
| 7 | `volume_l` | Whole litres, digits only, 0 to 5000. |
| 8 | `compressor` | `ON` or `OFF`. |
| 9 | `power` | `GRID`, `DG` (diesel generator) or `NONE`. |

An invalid line is **rejected**: count it, keep it with a short reason for `output/rejected.txt`, and carry on with the next line. A bad line must never stop the replay or the rest of its file.

## Duplicates

Two valid lines are duplicates when they have the **same cooler** and the **same moment in time** (compare `Instant`s, not text). Keep one reading and count every extra copy as a duplicate. Duplicates are always identical apart from how the time is written.

## Counting

For one replay:

```
lines = readings + duplicates + rejected
```

- `lines`: non-blank data lines in all files (headers not counted).
- `readings`: unique readings kept.
- `coolers`: distinct coolers with at least one reading.
