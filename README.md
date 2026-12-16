# VORA Coach

App Android (Kotlin + Jetpack Compose) de coaching de entrenamiento y nutrición, construida a partir del diseño de Figma para el parcial domiciliario de Taller de Programación 3 / Desarrollo de Aplicaciones Móviles (ORT Argentina, Prof. Martín Rivas, curso BE-TP3A y B).

## Integrantes

| Integrante | Área principal |
| :--- | :--- |
| María Fernanda Caballero | Navegación, inventario, README e integración |
| Alén Carbajal | Tema y componentes reutilizables |
| Joaquín Liendro | Entrenamiento (Retrofit + Room) |
| Enrique Wainstein | Nutrición (Room) |
| Lisandro Dinamarca | Asistente VORA, Progreso, Perfil y verificación visual |

## Enlaces
* **Figma:** https://www.figma.com/design/1nvbbfYNYmKAevuaG28J85/Parcial-Domiciliario-7-Oct-26
* **Servidor de la API:** https://tp3.martinrivas.ar/ (también se puede usar el servidor local del profe, ver *Probar con el servidor local*)
* **Video de demostración:** [PENDIENTE]
* **Tag de entrega:** `entrega-final`

## Estado del proyecto

Última actualización: 16/12/2026. Estados: ✅ hecho y probado · 🔶 en curso · ⬜ pendiente.

| Requisito | Estado | Detalle |
| :--- | :---: | :--- |
| Proyecto compila, Hilt configurado | ✅ | `@HiltAndroidApp`, `@AndroidEntryPoint` |
| Navegación entre áreas (NAV02–NAV04) | ✅ | Todas las pantallas del inventario están conectadas; ya no quedan pantallas temporales |
| Tema y componentes (UI01/UI02) | ✅ | Tema en `ui/theme` y componentes en `ui/components`; 5 comparaciones con Figma más abajo |
| Retrofit: GET /v1/workouts y /v1/workouts/{id} (RF01) | ✅ | `ApiService` + `WorkoutRepository`; cada tarjeta abre su propio detalle |
| Room: caché de entrenamientos (RF02) | ✅ | Tablas `workouts` y `exercises`. Un detalle ya visto se ve con el servidor apagado, y actualizar la lista no borra los ejercicios cacheados. Detalle nunca descargado: *"No disponible sin conexión."* |
| Room: comidas con validación, listado por fecha, borrado con confirmación, total diario (RF03/RF04) | ✅ | Registro manual validado, lista por día, detalle, borrado con confirmación y total diario. En el flujo demo, *"Add to Lunch"* también guarda en Room |
| Progreso nutricional semanal en Room (últimos 7 días) | ✅ | `MealDao.getMealsBetweenDates`, `MealRepository.getMealsBetweenDates`, `NutritionProgressViewModel` y `NutritionProgressScreen`: ventana de 7 días incluyendo hoy, días sin comidas en `0 kcal`, promedio diario sobre 7 días, estado vacío y actualización reactiva |
| Estados de carga / vacío / error con reintento (RF05) | ✅ | Probados con los escenarios del mock (ver más abajo). Un fallo de red no borra la caché |
| Separación DTO / Model / Entity + Repository (RF06) | ✅ | `data/remote/dto`, `domain/model`, `data/local/entity` con mappers; la UI solo ve `Model` |
| ViewModel con StateFlow y corrutinas (RF07) | ✅ | `WorkoutViewModel`, `NutritionViewModel` y `NutritionProgressViewModel`; la rotación conserva el estado y lo escrito en el formulario |
| Hilt para repositorios y ViewModels (RF08) | ✅ | `@HiltViewModel`, repositorios por constructor, `NetworkModule` y `DatabaseModule` |
| Tests unitarios | ✅ | 24 tests en `app/src/test` (validación de comidas, total diario, fechas, tipos) |
| Video y declaración de IA | ⬜ | Ver los apartados correspondientes más abajo |

## Inventario de pantallas

37 pantallas en 7 flujos, más una pantalla adicional de registro manual de comidas que no está en Figma pero es necesaria para RF03. El detalle completo (nombre en Figma, ruta, destinos y estado funcional o demo) está en `specs/02-screens.md`.

| Flujo | Pantallas |
| :--- | :---: |
| Acceso | 2 |
| Inicio | 2 |
| Asistente VORA | 6 |
| Entrenamiento | 7 |
| Nutrición | 8 (+1 adicional) |
| Progreso | 6 |
| Perfil | 6 |

Pantallas funcionales (datos reales): lista y detalle de entrenamientos (Retrofit + Room), comidas de Nutrición (Room) y el seguimiento semanal de calorías de los últimos 7 días en Progreso (`NutritionProgressScreen` + `NutritionProgressViewModel`). El resto son pantallas de demostración con datos de ejemplo, como indica la consigna.

Del flujo de Nutrición, *Add Food*, *Voice Logging*, *Analyzing*, *Analyse Meal* y *Review Meal* son demo (sin micrófono, cámara ni IA reales). *"Search Database"* muestra el aviso de modo demostración porque no tiene pantalla en Figma.

## Arquitectura

```text
UI (Compose) → ViewModel (StateFlow + corrutinas) → Repository → Retrofit (DTO)
                                                              → Room (Entity)
DTO → Model ← Entity   (mappers; la UI solo usa Model)