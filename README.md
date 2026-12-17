# Patrones de diseño — Amazon Locker

Programación II · Grado en Ingeniería Informática

Cada semana se aplica un patrón de diseño a la temática de los
[Amazon Locker](https://en.wikipedia.org/wiki/Amazon_Locker): taquillas de
autoservicio donde el cliente recoge su pedido tecleando un código. Cada patrón
tiene su paquete de código con tests unitarios.

| Tema | Patrón | Paquete |
|------|--------|---------|
| 4 | [Composite](#composite) | `amazonlocker.composite` |
| 6 | [Factory Method](#factory-method) | `amazonlocker.factorymethod` |
| 6 | [Abstract Factory](#abstract-factory) | `amazonlocker.abstractfactory` |
| 6 | [Singleton](#singleton) | `amazonlocker.abstractfactory` (las fábricas concretas) |
| 7 | [Builder](#builder)     | `amazonlocker.builder` |
| 8 | [Observer](#observer)   | `amazonlocker.observer` |
| 9 | [Strategy](#strategy)   | `amazonlocker.strategy` |
| 10 | [Decorator](#decorator) | `amazonlocker.decorator` |
| 11 | [Command](#command)     | `amazonlocker.command` |

```
FabricaLocker (Abstract Factory, Singleton) ──crea las piezas──┐
                                                               ▼
DirectorLocker + LockerBuilder  ──construye──▶  árbol Composite (Red > Taquilla > Columna > Casillero)
                                                        │
                                  Observer ◀──avisa─────┘
                                                        ▲
CentroReparto ──estrategia (Strategy)──elige casillero──┘
      ▲
      ├── Envio decorado (Decorator): seguro y aviso por SMS
      │
ConsolaOperador ──ejecuta / deshace / rehace (Command)──▶ CentroReparto y Casillero

ServicioEnvio ──crearEnvio() (Factory Method)──▶ Envio (básico o decorado) ──▶ CentroReparto
```

Los diagramas de clases están en `etc/` (`.drawio`, editables con
[draw.io](https://app.diagrams.net)) y sus imágenes en `etc/images/` (`.png` y `.svg`).

---

## Composite

### Problema

Una taquilla está formada por **columnas** y cada columna por **casilleros**
(pequeño, mediano, grande). Las taquillas se agrupan en **redes** (ciudad,
región...), y una red puede contener otras redes. El centro de reparto necesita
hacer las mismas preguntas a cualquier nivel: ¿cuántos casilleros libres hay?,
¿hay alguno GRANDE libre?, ¿qué ocupación tiene esta zona?

Sin el patrón, el cliente tendría que distinguir con `instanceof` si trata con
una red, una taquilla, una columna o un casillero. Con *Composite*, casilleros y
agrupaciones comparten la interfaz `ElementoLocker` y los compuestos delegan
recursivamente en sus hijos.

### Diagrama de clases

![Diagrama de clases del patrón Composite](etc/images/composite.png)

### Roles

| Rol | Clase |
|---|---|
| **Component** | `ElementoLocker` (abstracta) |
| **Leaf** | `Casillero` |
| **Composite** | `GrupoLocker` (abstracta), con los compuestos concretos `Columna`, `Taquilla` y `RedLockers` |
| **Client** | `CentroReparto` |

### Decisiones

- **Variante transparente:** `add`, `remove` y `getHijo` se declaran en el
  Component (`ElementoLocker`), así el cliente no necesita hacer *downcasting*.
  Para no perder seguridad, en la hoja lanzan `UnsupportedOperationException`;
  `esCompuesto()` permite consultarlo sin `instanceof`.
- **Referencia al padre:** `getPadre()` y `getRuta()`
  (`Red León > T1 > T1-A > T1-A2`). La gestiona solo `GrupoLocker` al hacer
  `add`/`remove` y evita que un elemento esté en dos grupos a la vez.
- **Restricción de tipos:** cada compuesto indica en `admite()` qué hijos
  acepta (`Columna` → `Casillero`, `Taquilla` → `Columna`, `RedLockers` →
  `Taquilla` o `RedLockers`). También se impiden ciclos.

### Diagrama de secuencia: asignar un paquete

El cliente pide un casillero GRANDE a la red y la petición baja por el árbol
hasta encontrar una hoja libre.

```mermaid
sequenceDiagram
    participant C as CentroReparto
    participant R as RedLockers León
    participant T as Taquilla Campus
    participant A as Columna A
    participant A1 as Casillero A1 (PEQUENO)
    participant A3 as Casillero A3 (GRANDE)

    C->>R: buscarCasilleroLibre(GRANDE)
    R->>T: buscarCasilleroLibre(GRANDE)
    T->>A: buscarCasilleroLibre(GRANDE)
    A->>A1: buscarCasilleroLibre(GRANDE)
    A1-->>A: null
    A->>A3: buscarCasilleroLibre(GRANDE)
    A3-->>A: A3
    A-->>T: A3
    T-->>R: A3
    R-->>C: A3
    C->>A3: depositar("PKG-001")
```

---

## Builder

### Problema

Montar el árbol de un locker a mano es largo y repetitivo: una taquilla
estándar tiene 3 columnas y 9 casilleros, y una red puede tener decenas de
taquillas. Además, con la misma configuración Amazon necesita dos cosas
distintas: el **árbol de objetos** para gestionar los paquetes y el **plano de
instalación** para el técnico.

Con *Builder*, el Director conoce los modelos de taquilla y el orden de montaje
(red → taquilla → columna → casillero), y cada ConcreteBuilder decide qué
representación se genera. El mismo proceso crea dos productos distintos.

### Diagrama de clases

![Diagrama de clases del patrón Builder](etc/images/builder.png)

### Roles

| Rol | Clase |
|---|---|
| **Director** | `DirectorLocker` (modelo `MODELO_ESTANDAR`) |
| **Builder** | `LockerBuilder` (abstracta) |
| **ConcreteBuilder** | `ArbolLockerBuilder` y `PlanoLockerBuilder` |
| **Product** | árbol de `ElementoLocker` y `PlanoInstalacion` |

### Decisiones

- **Sin clase abstracta de producto:** los productos (un árbol y un plano de
  texto) no comparten interfaz, así que `getResultado()` está en cada
  ConcreteBuilder.
- **Métodos vacíos por defecto:** `PlanoLockerBuilder` no sobrescribe
  `buildRed()` porque la red no se instala físicamente.
- **Ensamblaje:** cada parte se añade a la última parte contenedora construida
  (el casillero a la última columna...). `ArbolLockerBuilder` lanza
  `IllegalStateException` si el orden no es válido.

### Diagrama de secuencia: construir una taquilla estándar

```mermaid
sequenceDiagram
    participant Cl as Cliente
    participant B as ArbolLockerBuilder
    participant D as DirectorLocker

    Cl->>B: new ArbolLockerBuilder()
    Cl->>D: new DirectorLocker(builder)
    Cl->>D: construirTaquillaEstandar("T1", "Campus")
    D->>B: buildTaquilla("T1", "Campus")
    D->>B: buildColumna("T1-A")
    loop 4 veces
        D->>B: buildCasillero("T1-A1..A4", PEQUENO)
    end
    D->>B: buildColumna("T1-B")
    loop 3 veces
        D->>B: buildCasillero("T1-B1..B3", MEDIANO)
    end
    D->>B: buildColumna("T1-C")
    loop 2 veces
        D->>B: buildCasillero("T1-C1..C2", GRANDE)
    end
    Cl->>B: getResultado()
    B-->>Cl: Taquilla T1 (árbol Composite)
```

---

## Observer

### Problema

Cuando se deposita o se recoge un paquete cambia el estado del casillero y
también el de su columna, taquilla y red. Varios objetos dependen de ese estado:
la **luz de la puerta** (verde/roja), la **pantalla de la taquilla** (casilleros
libres) y la **alerta de logística** (ocupación de una red). Si el casillero los
llamase directamente quedaría acoplado a todos y habría que modificarlo cada vez
que se añade un dispositivo.

Con *Observer*, cada elemento del locker guarda una lista de observadores y les
avisa con `notifyObservers()` cuando cambia.

### Diagrama de clases

![Diagrama de clases del patrón Observer](etc/images/observer.png)

### Roles

| Rol | Clase |
|---|---|
| **Subject** | `Subject` (abstracta) |
| **ConcreteSubject** | `Casillero` (y por propagación `Columna`, `Taquilla`, `RedLockers`) |
| **Observer** | `Observer` (interfaz) |
| **ConcreteObserver** | `IndicadorLuz`, `PantallaTaquilla` y `AlertaOcupacion` |

### Decisiones

- **`ElementoLocker` hereda de `Subject`:** se puede observar cualquier nivel
  del árbol.
- **Propagación hacia arriba:** tras avisar a sus observadores, cada elemento
  avisa a su padre. Por eso la pantalla solo observa la taquilla, no sus 9
  casilleros.
- **Modelo pull:** `update()` no recibe datos; cada observador guarda una
  referencia a su sujeto y le consulta el estado.
- **Quién y cuándo notifica:** el propio sujeto, al final de `depositar()` y
  `retirar()`, cuando su estado ya es coherente. Si la operación falla no se
  notifica.

### Diagrama de secuencia: depositar un paquete

El casillero avisa a su luz y el aviso sube por el árbol hasta la taquilla,
que actualiza su pantalla.

```mermaid
sequenceDiagram
    participant CR as CentroReparto
    participant C as Casillero T1-A1
    participant L as IndicadorLuz
    participant Col as Columna T1-A
    participant T as Taquilla T1
    participant P as PantallaTaquilla

    CR->>C: depositar("PKG-001")
    C->>C: notifyObservers()
    C->>L: update()
    L->>C: estaLibre()
    C-->>L: false (luz ROJA)
    C->>Col: notifyObservers() (padre)
    Col->>T: notifyObservers() (padre)
    T->>P: update()
    P->>T: getCasillerosLibres()
    T-->>P: 8
```

---

## Strategy

### Problema

Cuando llega un paquete, el centro de reparto tiene que decidir **en qué
casillero** dejarlo, y no siempre interesa el mismo criterio: lo más rápido es
coger el primer casillero libre; si la taquilla está casi llena conviene usar
un casillero más grande antes que rechazar el paquete; y en una red con varias
taquillas interesa repartir la carga para que no se llene siempre la primera.

Meter todos los criterios en `CentroReparto` con `if`/`switch` lo haría crecer
con cada nuevo criterio. Con *Strategy*, cada algoritmo va en su propia clase
con una interfaz común y el centro se configura con uno de ellos (y puede
cambiarlo en tiempo de ejecución).

### Diagrama de clases

![Diagrama de clases del patrón Strategy](etc/images/strategy.png)

### Roles

| Rol | Clase |
|---|---|
| **Strategy** | `EstrategiaAsignacion` (interfaz) |
| **ConcreteStrategy** | `AsignacionPrimerLibre` y `AsignacionEquilibrada` |
| **Context** | `CentroReparto` |

### Decisiones

- **Comunicación context-strategy:** el contexto pasa a la estrategia los
  datos que necesita (`zona` y `tamano`) en cada llamada, así las
  estrategias no tienen estado y se pueden compartir entre centros.
- **La estrategia solo decide:** `elegirCasillero()` devuelve el casillero
  pero no deposita el paquete; depositarlo (y por tanto notificar a los
  observadores) sigue siendo cosa del contexto.
- **Estrategia por defecto:** `new CentroReparto()` usa `AsignacionPrimerLibre`,
  que es el comportamiento que tenía antes, así que el código existente no
  cambia. Con `setEstrategia()` se cambia en tiempo de ejecución.
- **Datos encapsulados:** `AsignacionEquilibrada` calcula la ocupación de cada
  taquilla, algo que el centro no necesita conocer.

### Diagrama de secuencia: asignar con la estrategia equilibrada

```mermaid
sequenceDiagram
    participant Cl as Cliente
    participant CR as CentroReparto
    participant E as AsignacionEquilibrada
    participant R as RedLockers
    participant C as Casillero T2-A1

    Cl->>CR: setEstrategia(new AsignacionEquilibrada())
    Cl->>CR: asignarPaquete(red, "PKG-002", PEQUENO)
    CR->>E: elegirCasillero(red, PEQUENO)
    E->>R: createCasilleroIterator()
    Note over E: elige el casillero libre de<br/>la taquilla menos ocupada
    E-->>CR: T2-A1
    CR->>C: depositar("PKG-002")
    CR-->>Cl: T2-A1
```

---

## Decorator

### Problema

Al enviar un paquete a un locker el cliente puede contratar servicios extra:
**seguro** y **aviso por SMS**. Cada uno cambia el precio y la descripción,
y se pueden combinar libremente. Con herencia harían falta subclases para
todas las combinaciones (`EnvioConSeguro`, `EnvioConSms`, `EnvioConSeguroYSms`...).

Con *Decorator*, cada servicio es un objeto que envuelve al envío, tiene su
misma interfaz y añade su parte antes o después de delegar en él. Los
servicios se añaden en tiempo de ejecución y se pueden apilar.

### Diagrama de clases

![Diagrama de clases del patrón Decorator](etc/images/decorator.png)

### Roles

| Rol | Clase |
|---|---|
| **Component** | `Envio` (interfaz) |
| **ConcreteComponent** | `EnvioBasico` |
| **Decorator** | `EnvioDecorator` (abstracta) |
| **ConcreteDecorator** | `SeguroDecorator` y `AvisoSmsDecorator` |

### Decisiones

- **Interfaz sencilla:** `Envio` solo tiene cinco consultas, así que los
  decoradores son pequeños.
- **Delegación por defecto:** `EnvioDecorator` reenvía todas las operaciones
  al envío decorado; cada decorador concreto solo sobrescribe lo que cambia.
- **Estado y comportamiento añadidos:** `SeguroDecorator` añade estado
  (`valorDeclarado`) y `AvisoSmsDecorator` un método nuevo (`generarSms()`).
- **Transparencia para el cliente:** `CentroReparto.asignarPaquete(zona, envio)`
  recibe un `Envio` y no sabe qué extras lleva.
- **El decorador no es el componente:** el envío original no cambia. Por eso
  hay que usar siempre el decorador más externo, que es el que suma todos
  los extras.

### Strategy vs. Decorator

Los dos cambian el comportamiento sin herencia, pero de forma distinta:
*Strategy* cambia **las tripas** de un objeto (el centro sigue siendo el mismo
y le cambiamos el algoritmo), mientras que *Decorator* cambia **la piel**
(envuelve al objeto desde fuera y este no sabe que está decorado). Con
Strategy se elige *un* algoritmo; con Decorator se *apilan* varios añadidos.

### Diagrama de secuencia: coste de un envío decorado

`AvisoSms(Seguro(EnvioBasico))`: la llamada baja por la cadena y cada
decorador suma su parte al volver.

```mermaid
sequenceDiagram
    participant Cl as Cliente
    participant S as AvisoSmsDecorator
    participant Sg as SeguroDecorator
    participant B as EnvioBasico

    Cl->>S: getCoste()
    S->>Sg: getCoste()
    Sg->>B: getCoste()
    B-->>Sg: 2,50
    Sg-->>S: 2,50 + 3,00 (seguro)
    S-->>Cl: 5,50 + 0,25 (SMS) = 5,75
```

---

## Command

### Problema

El operador del centro de reparto deposita paquetes, entrega paquetes a los
clientes y cambia la estrategia de asignación. Si se equivoca (deposita un
paquete que no era, entrega el paquete equivocado...) necesita **deshacer**
la operación, y a veces **rehacer** lo que acaba de deshacer. Si la consola
llamase directamente a `CentroReparto` y `Casillero`, tendría que saber cómo
revertir cada operación y guardar a mano los datos necesarios.

Con *Command*, cada operación es un objeto que sabe ejecutarse, deshacerse
y rehacerse, y guarda el estado que necesita para ello. La consola (Invoker)
solo los ejecuta y los apila, sin saber qué hacen.

### Diagrama de clases

![Diagrama de clases del patrón Command](etc/images/command.png)

### Roles

| Rol | Clase |
|---|---|
| **Command** | `Comando` (interfaz) y `ComandoDeshacible` (añade `deshacer()` y `rehacer()`) |
| **ConcreteCommand** | `ComandoDepositar`, `ComandoRecoger`, `ComandoCambiarEstrategia` y `ComandoMostrarEstado` |
| **Invoker** | `ConsolaOperador` |
| **Receiver** | `CentroReparto`, `Casillero` y `ElementoLocker` |
| **Client** | `Main` (crea los comandos y les asigna su receptor) |

### Comandos

| Comando | ¿Tonto? | Undo | Redo | Estado que guarda |
|---|:-:|:-:|:-:|---|
| `ComandoDepositar` | no | ✔ retira el paquete | ✔ lo deposita en el **mismo** casillero | casillero elegido |
| `ComandoRecoger` | no | ✔ devuelve el paquete al casillero | ✔ lo retira otra vez | casillero de donde se recogió |
| `ComandoCambiarEstrategia` | no | ✔ restaura la estrategia anterior | ✔ vuelve a poner la nueva | estrategia anterior |
| `ComandoMostrarEstado` | **sí** | — | — | nada |

### Decisiones

- **Dos interfaces:** no todas las operaciones se pueden deshacer, así que
  `deshacer()`/`rehacer()` van en `ComandoDeshacible`. La consola ejecuta
  cualquier `Comando` pero solo apila los deshacibles.
- **Comando tonto:** `ComandoMostrarEstado` solo delega en
  `ElementoLocker.mostrar()`; no guarda estado porque no cambia nada.
- **Qué se guarda para el undo:** solo lo imprescindible. `ComandoDepositar`
  no sabe de antemano dónde irá el paquete (lo decide la estrategia), así
  que guarda el casillero que devuelve el centro al ejecutar.
- **Redo distinto de ejecutar:** rehacer un depósito no vuelve a llamar al
  centro, porque si entretanto ha cambiado la estrategia elegiría otro
  casillero. Rehacer debe dejar exactamente el estado que dejó `ejecutar()`.
- **N niveles de undo/redo:** la consola usa dos pilas. Ejecutar un comando
  nuevo vacía la de rehacer.
- **Operaciones fallidas:** si `ejecutar()`, `deshacer()` o `rehacer()` lanzan
  una excepción (no hay hueco, el paquete ya no está...), las pilas no
  cambian, así que el historial sigue siendo coherente.
- **Observer sigue funcionando:** los comandos usan `depositar()` y
  `retirar()` del casillero, así que deshacer y rehacer también avisan a las
  luces y pantallas.

### Diagrama de secuencia: depositar, deshacer y rehacer

```mermaid
sequenceDiagram
    participant Cl as Cliente (Main)
    participant Co as ConsolaOperador
    participant D as ComandoDepositar
    participant CR as CentroReparto
    participant C as Casillero T9-C1

    Cl->>D: new ComandoDepositar(centro, zona, "PKG-200", GRANDE)
    Cl->>Co: ejecutar(D)
    Co->>D: ejecutar()
    D->>CR: asignarPaquete(zona, "PKG-200", GRANDE)
    CR->>C: depositar("PKG-200")
    CR-->>D: T9-C1 (se guarda para undo/redo)
    Note over Co: pilaDeshacer.push(D)<br/>pilaRehacer.clear()

    Cl->>Co: deshacer()
    Co->>D: deshacer()
    D->>C: retirar()
    Note over Co: pilaDeshacer.pop() → pilaRehacer.push(D)

    Cl->>Co: rehacer()
    Co->>D: rehacer()
    D->>C: depositar("PKG-200")
    Note over Co: pilaRehacer.pop() → pilaDeshacer.push(D)
```

---

## Patrones creacionales (Tema 6)

Los tres patrones del tema esconden **cómo se crean** los objetos: el código
que los usa ya no hace `new` de clases concretas. No son excluyentes, y aquí
se combinan: cada método de creación de la Abstract Factory es un factory
method, y las fábricas concretas son Singleton.

## Factory Method

### Problema

Amazon ofrece dos servicios de envío a locker: el **estándar** (envío básico)
y el **premium** (con seguro y aviso por SMS incluidos). Enviar un paquete
siempre es lo mismo: crear el envío y pedir al centro de reparto un casillero
para él. Lo único que cambia es **qué envío se crea**.

Con *Factory Method*, `ServicioEnvio` implementa el proceso (`enviar()`) y
deja a sus subclases la decisión de qué clase de `Envio` instanciar,
redefiniendo el método factoría `crearEnvio()`. Para añadir un servicio nuevo
basta con una subclase; `enviar()` no cambia.

### Diagrama de clases

![Diagrama de clases del patrón Factory Method](etc/images/factorymethod.png)

### Roles

| Rol | Clase |
|---|---|
| **Product** | `Envio` (interfaz del patrón Decorator) |
| **ConcreteProduct** | `EnvioBasico`, y el envío decorado `AvisoSmsDecorator(SeguroDecorator(EnvioBasico))` |
| **Creator** | `ServicioEnvio` (abstracta): `enviar()` es el *anOperation()* que llama a `crearEnvio()` |
| **ConcreteCreator** | `ServicioEnvioEstandar` y `ServicioEnvioPremium` |

### Decisiones

- **Creator abstracto:** `crearEnvio()` no tiene implementación por defecto,
  así cada servicio tiene que decidir qué envío crea.
- **Método factoría `protected`:** el cliente no crea envíos sueltos, solo
  llama a `enviar()`. Los tests están en el mismo paquete y sí pueden llamarlo.
- **Combinado con Decorator:** el servicio premium monta la cadena de
  decoradores dentro del método factoría, y ni el Creator ni el centro de
  reparto saben que el envío va decorado.
- **Datos del ConcreteCreator:** el teléfono del premium se pasa al
  constructor (y se valida ahí), porque la firma de `crearEnvio()` es igual
  para todos los servicios.

### Diagrama de secuencia: envío premium

```mermaid
sequenceDiagram
    participant Cl as Cliente
    participant S as ServicioEnvioPremium
    participant CR as CentroReparto
    participant C as Casillero F1-B2

    Cl->>S: enviar(zona, "FRESH-2", MEDIANO)
    S->>S: crearEnvio("FRESH-2", MEDIANO)
    Note over S: new AvisoSmsDecorator(<br/>new SeguroDecorator(<br/>new EnvioBasico(...)))
    S->>CR: asignarPaquete(zona, envio)
    CR->>C: depositar("FRESH-2")
    CR-->>S: F1-B2
    S-->>Cl: envio
```

---

## Abstract Factory

### Problema

Además de las taquillas normales, Amazon instala **taquillas refrigeradas**
para la compra de Amazon Fresh. Una taquilla refrigerada necesita columnas
refrigeradas, y estas casilleros refrigerados: las piezas de una familia
**están hechas para usarse juntas** y no se pueden mezclar con las de otra.

El `ArbolLockerBuilder` hacía `new Taquilla`, `new Columna` y `new Casillero`,
así que solo podía montar taquillas normales. Con *Abstract Factory*, el
builder pide las piezas a una `FabricaLocker` y no conoce las clases
concretas. Con la fábrica refrigerada, el mismo `DirectorLocker` monta una
taquilla refrigerada sin cambiar nada.

### Diagrama de clases

![Diagrama de clases de los patrones Abstract Factory y Singleton](etc/images/abstractfactory.png)

### Roles

| Rol | Clase |
|---|---|
| **AbstractFactory** | `FabricaLocker` (abstracta) |
| **ConcreteFactory** | `FabricaLockerEstandar` y `FabricaLockerRefrigerada` |
| **AbstractProduct** | `Taquilla`, `Columna` y `Casillero` |
| **ConcreteProduct** | familia estándar: `Taquilla`, `Columna`, `Casillero`; familia refrigerada: `TaquillaRefrigerada`, `ColumnaRefrigerada`, `CasilleroRefrigerado` |
| **Client** | `ArbolLockerBuilder` (Builder) |

### Decisiones

- **Productos abstractos que ya existían:** como en el ejemplo del laberinto
  (`Room` → `MinedRoom`), los productos refrigerados heredan de las clases
  del Composite, así el resto del sistema (centro de reparto, observadores,
  comandos...) los trata igual que a los normales.
- **Consistencia entre productos:** `TaquillaRefrigerada` solo admite
  `ColumnaRefrigerada`, y esta solo `CasilleroRefrigerado` (con el `admite()`
  del Composite). Si alguien mezcla familias a mano, se lanza
  `IllegalArgumentException`.
- **Un factory method por producto:** `crearTaquilla()`, `crearColumna()` y
  `crearCasillero()`. No se usa un único `crear(tipo)` parametrizado, porque
  obligaría a hacer *downcasting* y no sería seguro.
- **La red no es parte de la familia:** una `RedLockers` puede mezclar
  taquillas normales y refrigeradas, así que la sigue creando el builder.
- **Compatible con lo anterior:** `new ArbolLockerBuilder()` usa la fábrica
  estándar, así que el código y los tests existentes no cambian.

### Diagrama de secuencia: montar una taquilla refrigerada

```mermaid
sequenceDiagram
    participant Cl as Cliente
    participant F as FabricaLockerRefrigerada
    participant B as ArbolLockerBuilder
    participant D as DirectorLocker

    Cl->>F: FabricaLocker.getInstance("REFRIGERADA")
    F-->>Cl: instancia única
    Cl->>B: new ArbolLockerBuilder(fabrica)
    Cl->>D: construirTaquillaEstandar("F1", "Mercado")
    D->>B: buildTaquilla("F1", "Mercado")
    B->>F: crearTaquilla("F1", "Mercado")
    F-->>B: TaquillaRefrigerada
    D->>B: buildColumna("F1-A")
    B->>F: crearColumna("F1-A")
    F-->>B: ColumnaRefrigerada
    D->>B: buildCasillero("F1-A1", PEQUENO)
    B->>F: crearCasillero("F1-A1", PEQUENO)
    F-->>B: CasilleroRefrigerado
    Note over D,B: ... resto de columnas y casilleros
```

---

## Singleton

### Problema

Las fábricas no tienen estado: dos `FabricaLockerRefrigerada` harían
exactamente lo mismo. No tiene sentido crear una nueva cada vez que se monta
una taquilla, y todos los clientes deberían usar la misma desde un punto de
acceso conocido.

Con *Singleton*, cada fábrica concreta se encarga de crear su **única
instancia** y ofrece un método estático `getInstance()` para obtenerla.

### Roles

| Rol | Clase |
|---|---|
| **Singleton** | `FabricaLockerEstandar` y `FabricaLockerRefrigerada` (campo estático `instancia` y método estático `getInstance()`) |

El diagrama de clases es el de [Abstract Factory](#abstract-factory).

### Decisiones

- **Constructor privado:** nadie puede hacer `new FabricaLockerRefrigerada()`;
  la única forma de obtenerla es `getInstance()`. Las clases son `final`.
- **Inicialización perezosa:** la instancia se crea la primera vez que se
  pide, como en el ejemplo de las transparencias.
- **Una instancia por fábrica concreta:** en las transparencias,
  `MazeFactory.getInstance(type)` guarda una sola instancia y el primer tipo
  pedido se queda fijo para siempre. Aquí cada familia tiene su propio
  Singleton, así se pueden usar las dos fábricas a la vez (una red con
  taquillas normales y refrigeradas). `FabricaLocker.getInstance(tipo)` es
  el punto de acceso por nombre: devuelve la instancia única del tipo pedido.
- **Sin hilos:** el programa es secuencial, así que no hace falta
  sincronizar `getInstance()`.

---

## Estructura

```
pom.xml
etc/                       diagramas UML (.drawio) y sus imágenes (etc/images)
src/main/java/amazonlocker/
├── composite/             Composite (+ CentroReparto, Context del Strategy)
├── factorymethod/         ServicioEnvio (Creator) y servicios estándar y premium
├── abstractfactory/       FabricaLocker, fábricas Singleton y productos refrigerados
├── builder/               LockerBuilder, Director, ConcreteBuilders, PlanoInstalacion
├── observer/              Subject, Observer y observadores concretos
├── strategy/              EstrategiaAsignacion y estrategias concretas
├── decorator/             Envio, EnvioBasico y decoradores
├── command/               Comando, comandos concretos y ConsolaOperador (Invoker)
└── Main.java              demo de todos los patrones juntos
src/test/java/amazonlocker/   tests JUnit 5
```

## Ejecución

```bash
mvn test                                                  # tests unitarios
mvn compile exec:java -Dexec.mainClass=amazonlocker.Main  # demo
```
