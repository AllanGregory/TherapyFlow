# Banco de Dados

## Objetivo

Todos os dados serão locais utilizando Room.

No futuro poderá existir sincronização com Azure.

---

## Workspace

Representa uma clínica ou consultório.

Campos

id

name

createdAt

---

## User

id

workspaceId

name

email

password

role

Roles

Administrador

Psicólogo

Paciente

Recepcionista (futuro)

---

## Patient

id

workspaceId

psychologistId

name

phone

email

cpf

birthDate

address

notes

---

## Availability

id

psychologistId

weekday

startHour

endHour

sessionDuration

---

## Session

id

patientId

psychologistId

date

startTime

duration

status

price

paymentStatus

paymentDate

notes

---

## Relacionamentos

Workspace

↓

Psychologist

↓

Patient

↓

Session
