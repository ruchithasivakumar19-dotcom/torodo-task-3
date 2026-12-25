# Cold-chain alert rules

**Dhenugiri Milk Producers' Co-operative (fictional)** — cold-chain operations, version 2

Milk must be chilled to **4.0 °C or below** and kept there until the tanker collects it. These four rules tell the operations desk when something went wrong. Implement them exactly as written: the desk compares your alert list with its own logbook.

## Before any rule runs

For each cooler separately:

1. Take that cooler's valid readings from **all** files.
2. Remove duplicates (same moment; see `telemetry_format.md`).
3. Sort them **oldest first**.

Each rule then looks at one cooler's list. "Consecutive readings" means neighbours in this sorted list, even if there is a time gap between them. Compare temperatures in tenths of a degree (`Reading.tempTenths()`), never as `double`.

## WARM_MILK

- A **pour** happens at a reading whose `volume_l` is **at least 10 litres higher** than the previous reading's. (Fresh milk arrives at about 34 °C, so the tank warms up for a while. Smaller changes are just the level sensor wobbling.) The first reading of the day is never a pour.
- The **grace period** of a pour lasts **150 minutes**: a reading at time *t* is in grace when some pour happened at time *p* with *p* ≤ *t* < *p* + 150 minutes.
- A reading is **warm** when temperature is **above 4.0 °C**, volume is **above 200 litres**, and it is **not** in a grace period.
- Raise one alert for every unbroken run of consecutive warm readings whose duration (last warm reading − first warm reading) is **30 minutes or more**.
- `start` = first warm reading, `end` = last warm reading.
- `detail` = `max=` the highest temperature in the run, one decimal place, then `C`. Example: `max=6.2C`.

## POWER_GAP

- Find each unbroken run of consecutive readings with `power` = `NONE`.
- `start` = the first `NONE` reading.
- `end` = the first reading after the run (power is back, on `GRID` or `DG`). If the run lasts to the last reading of the day, `end` = that last reading.
- Raise an alert when `end − start` is **20 minutes or more**.
- `detail` = `restored=GRID`, `restored=DG` or `restored=NOT_RESTORED`.

## SENSOR_STUCK

- A real temperature always moves a little. Raise an alert for every run of **20 or more** consecutive readings with exactly the same temperature (to 0.1 °C).
- `start` = first reading of the run, `end` = last reading of the run.
- `detail` = `value=` the temperature with one decimal place, `C`, a space, `readings=` and the run length. Example: `value=3.6C readings=41`.

## SILENT_COOLER

- Raise an alert when two consecutive readings are **more than 15 minutes** apart.
- `start` = the earlier reading, `end` = the later reading. `detail` is empty.
- This rule is already written (`SilentCoolerRule`). Use it as your pattern.

## Output

`output/alerts.csv`, one header line, then one line per alert:

```
alert,cooler_id,start,end,minutes,detail
SILENT_COOLER,BMC-03,2026-11-21T07:00:00+05:30,2026-11-21T07:16:00+05:30,16,
```

- Sorted by cooler ID, then start time, then alert type in the order WARM_MILK, POWER_GAP, SENSOR_STUCK, SILENT_COOLER.
- Times in India time, written `yyyy-MM-dd'T'HH:mm:ssXXX`.
- `minutes` = whole minutes from start to end.
- Numbers always use a dot as the decimal mark, whatever language your computer uses.

`TelemetryHubApp` already writes this file from the `Alert` objects. Your job is to produce the right alerts.
