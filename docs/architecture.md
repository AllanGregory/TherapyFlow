# Arquitetura

## Objetivo

TherapyFlow é um aplicativo Android voltado para gerenciamento de clínicas e consultórios de psicologia.

O projeto deverá crescer para um MicroSaaS.

A arquitetura deverá ser preparada para evolução.

---

## Tecnologias

Kotlin

Jetpack Compose

Material 3

Room

DataStore

Navigation Compose

Coroutines

StateFlow

MVVM

Clean Architecture

Repository Pattern

UseCases

Dependency Injection

---

## Estrutura

data/

- entity
- dao
- datasource
- repository

domain/

- model
- repository
- usecase

presentation/

- login
- dashboard
- patients
- sessions
- reports
- settings

ui/

- components
- theme

di/

- AppContainer
- Providers

---

## Fluxo

UI

↓

ViewModel

↓

UseCase

↓

Repository

↓

Room

Nunca acessar Room diretamente pela UI.

---

## Regras

Uma tela = um ViewModel.

Nunca colocar regra de negócio em Composable.

Toda regra deverá ficar em UseCases.

Toda persistência deverá passar pelo Repository.

Nunca acessar Room diretamente.
