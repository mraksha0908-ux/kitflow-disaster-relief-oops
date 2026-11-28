# KitFlow: Priority-Based Disaster Relief Supply Allocation System

Thiagarajar College of Engineering, Madurai — Department of Information Technology  
Course: **22IT321 Object Oriented Programming** (Academic Year 2026–2027)

## Team Members
1. **Sharmila Mai C M** (2503917720522221)
2. **Raksha M** (2503917720522196)
3. **Nandhini Priya N** (2503917720522324)

## Project Structure (7 Packages, 28 Java Files)
- `com.kitflow` — `Main`
- `com.kitflow.api` — `Prioritizable`, `Persistable`
- `com.kitflow.exception` — `KitFlowException`, `InvalidInputException`, `InsufficientStockException`, `EntityNotFoundException`
- `com.kitflow.model` — `ReliefKit`, `FoodKit`, `WaterKit`, `MedicalKit`, `ShelterKit`, `KitFactory`, `DisasterZone`, `ReliefRequest`, `AllocationRecord`, `RequestStatus`
- `com.kitflow.service` — `ZoneRegistry`, `InventoryService`, `AllocationEngine`, `DispatchWorker`, `ReportService`
- `com.kitflow.util` — `FileStore`, `AppLogger`, `DataSeeder`
- `com.kitflow.ui` — `ConsoleApp`, `KitFlowGUI`, `KitFlowPanel`

## Compile & Run (Windows Command Prompt)
```cmd
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt

java -cp out com.kitflow.Main demo
java -cp out com.kitflow.Main console
java -cp out com.kitflow.Main gui
```

## Compile & Run (Windows PowerShell)
```powershell
(Get-ChildItem -Recurse -Filter *.java src).FullName | Set-Content -Encoding ASCII sources.txt
javac -d out @sources.txt

java -cp out com.kitflow.Main demo
java -cp out com.kitflow.Main console
java -cp out com.kitflow.Main gui
```

## Compile & Run (Linux / macOS)
```bash
javac -d out $(find src -name "*.java")
java -cp out com.kitflow.Main demo
```
