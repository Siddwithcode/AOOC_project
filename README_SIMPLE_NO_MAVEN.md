# Simple Banking System (No Maven)

This project runs without Maven.

## 1) Requirements

- Java 17+ installed
- MongoDB running at: `mongodb://127.0.0.2:27017/`
- MongoDB Java Driver JAR files in `lib/` folder

## 2) Download MongoDB Driver JARs

Download these JARs and put them in `lib/`:

- `mongodb-driver-sync`
- `mongodb-driver-core`
- `bson`

You can get them from Maven Central website.

## 3) Compile and Run (Manual Commands)

Run these commands from project root:

```powershell
if (!(Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
Get-ChildItem -Recurse -Filter *.java src/main/java | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac -cp "lib/*;src/main/resources" -d out @sources.txt
java -cp "out;src/main/resources;lib/*" main.BankingApplication
```

Optional cleanup:

```powershell
Remove-Item sources.txt
```

## 4) Change DB URL

Edit:

`src/main/resources/config.properties`

and update:

`mongo.uri=...`
