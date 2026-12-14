# Quickstart: валідація прототипу (feature 002)

## Передумови
- Встановлений JDK (перевірка: javac -version та java -version).
- Робоча директорія: корінь репозиторію ehiclerental.

## Компіляція (PowerShell)
`powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
`

## Запуск демо-сценарію
`powershell
java -cp out RentalDemo
`

## Очікуваний результат (перевірка вручну)
У консолі (українською) видно послідовність:
- UC1: перевірка доступності → Бронювання ... створено.
- UC2: Оренду підтверджено → Транспорт розблоковано → Поїздку розпочато (локація/трекінг).
- UC4: Поїздку завершено → Тривалість ... хв → Рахунок ... сума ... (сума детермінована).
- UC3 (альтернативна гілка): повідомлення про недоступність/альтернативу та Дефект зареєстровано ... / Транспорт виведено з ладу.

Примітка: деталі класів/зв'язків — у specs/002-java-rental-prototype/data-model.md, контракт виводу — у specs/002-java-rental-prototype/contracts/cli-demo-contract.md.
