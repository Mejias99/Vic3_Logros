package com.example.v3logros.data.database

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.v3logros.data.entity.LogrosE
import com.example.v3logros.data.entity.UsuarioE
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.v3logros.data.entity.InsigniaE
import com.example.v3logros.data.entity.PaisE
import com.example.v3logros.data.entity.RarezaE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.v3logros.data.dao.*

@Database(
    entities = [LogrosE::class, PaisE::class, RarezaE::class, UsuarioE::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Proporciona acceso al DAO de rarezas.
     */
    abstract fun rarezasDao(): RarezasDao

    /**
     * Proporciona acceso al DAO de países.
     */
    abstract fun paisesDao(): PaisesDao

    /**
     * Proporciona acceso al DAO de logros.
     */
    abstract fun logroDao(): LogrosDao

    /**
     * Proporciona acceso al DAO de usuario.
     */
    abstract fun usuarioDao(): UsuarioDao

    companion object {
        /**
         * Instancia única de la base de datos.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Obtiene o crea la instancia de la base de datos usando el contexto de aplicación.
         * Se precargan datos esenciales al momento de la creación de la base de datos.
         *
         * @param context Contexto de la aplicación.
         * @return Instancia única de [AppDatabase].
         */
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "V3logros_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    INSTANCE?.let { database ->
                                        database.logroDao().insertarLogros(preCargarLogros())
                                        database.rarezasDao().insertarRarezas(preCargarRarezas())
                                        database.paisesDao().insertarPaises(preCargarPaises())
                                    }
                                } catch (e: Exception) {
                                    Log.e("error en el Callback", "Error al precargar la base de datos", e)
                                }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * Precarga la lista de rarezas que se insertará al iniciar la base de datos.
         *
         * @return Lista de [RarezaE].
         */
        suspend fun preCargarRarezas(): List<RarezaE> {
            return listOf(
                RarezaE(1, "Frecuente"),
                RarezaE(2, "Raro"),
                RarezaE(3, "Muy raro"),
                RarezaE(4, "Exclusivo"),
                RarezaE(5, "Ultraexclusivo"),
                RarezaE(6, "Legendario")
            )
        }

        /**
         * Precarga la lista de países que se insertará al iniciar la base de datos.
         *
         * @return Lista de [PaisE].
         */
        suspend fun preCargarPaises(): List<PaisE> {
            return listOf(
                PaisE(1, "Cualquiera"),
                PaisE(2, "España"),
                PaisE(3, "EE.UU"),
                PaisE(4, "Alemania"),
                PaisE(5, "Francia"),
                PaisE(6, "Compañía Británica de la India"),
                PaisE(7, "Paraguay"),
                PaisE(8, "Herat"),
                PaisE(9, "Estados Pontificios"),
                PaisE(10, "Cracovia"),
                PaisE(11, "Japón"),
                PaisE(12, "Brasil"),
                PaisE(13, "dinastía Qing"),
                PaisE(14, "Egipto"),
                PaisE(15, "Imperio otomano"),
                PaisE(16, "Austria"),
                PaisE(17, "Gran Bretaña"),
                PaisE(18, "Italia"),
                PaisE(19, "Prusia"),
                PaisE(20, "Nueva Granada"),
                PaisE(21, "Kafiristán "),
                PaisE(22, "Corea"),
                PaisE(23, "Suecia"),
                PaisE(24, "Imperio mogol"),
                PaisE(25, "Persia"),
                PaisE(26, "Punjab"),
                PaisE(27, "Circasia"),
                PaisE(28, "Piratini"),
                PaisE(29, "Grão-Para"),
                PaisE(30, "Bolivia"),
                PaisE(31, "México"),
                PaisE(32, "Lanfang"),
                PaisE(33, "Argelia"),
                PaisE(34, "Imperio sij"),
                PaisE(35, "Luxemburgo"),
                PaisE(36, "Finlandia "),
                PaisE(37, "Rusia")
            )
        }
        /**
         * Precarga una lista de logros para insertar en la base de datos al crearla.
         *
         * Esta función proporciona un conjunto inicial de logros, cada uno con su nombre, descripción, rareza, imagen, país
         * y una guía textual en español para su obtención.
         *
         * @return Lista de [LogrosE] con contenido predefinido.
         */
        suspend fun preCargarLogros(): List<LogrosE> {
            return listOf(
                LogrosE(nombre = "Como sardinas en lata", descripcion = "Ten un objetivo de migración cultural en uno de tus estados", IDrareza = 1, imagen= "como_sardinas_en_lata.jpg", IDpais = 1, guia = "En alguno de tus estados:\n• Nivel de vida subiendo\n• Tasa de desempleo baja o inexistente\n• No existen leyes o motivos por los que los extranjeros no quieren inmigrar"),

                LogrosE(nombre = "Institucional", descripcion = "Ten una institución al nivel máximo de inversión", IDrareza = 1, imagen= "institucional.jpg", IDpais =1, guia = "• Tu país debe haber creado una institución (ministerio del interior, escuelas, hospitales..)\n• Debes aumentar la inversión de una de las instituciones a nivel 5\n\nPara desbloquear los niveles bloqueados de inversión debes aprobar ciertas leyes o investigar ciertas tecnologías."),

                LogrosE(nombre = "Siglo victoriano", descripcion = "Juega la campaña completa desde 1836 hasta 1936", IDrareza = 1, imagen= "siglo_victoriano.jpg", IDpais =1, guia = "Consigue que pase el tiempo hasta 1936 sin que te anexione otro estado (por guerras o revoluciones)"),

                LogrosE(nombre = "Primer vuelo", descripcion = "Sé la primera nación del mundo en volar aeroplanos", IDrareza = 1, imagen= "primer_vuelo.jpg", IDpais =1, guia = "Dado que las investigaciones de la IA son aleatorias debemos centrarnos en conseguir antes que ningún otro país la tecnología 'Aviación Militar'.\n\nConsejo: si quieres obtener este logro rápidamente escoge un país con una investigación previa considerable en Tecnologías Militares y dale a investigar 'Aviación Militar', las tecnologías necesarias se pondrán en cola y solo tendrás que dejar pasar el tiempo."),

                LogrosE(nombre = "¡Quiero hechos, no palabras!", descripcion = "Aprueba la Ley del Sufragio Femenino", IDrareza = 1, imagen= "quiero_hechos_no_palabras.jpg", IDpais =1, guia = "Para aprobar esta ley debes haber investigado la tecnología 'Feminismo' en la rama Sociedad\n\nConsejo: los Terratenientes y los líderes de grupos de interés con ideología tradicionalista no te dejarán promulgar esta ley. Reduce su fuerza política o elíminalos con decisiones que conlleven su muerte o retirada. También puedes promover un movimiento político que presione al grupo de interés a cambiar de ideología."),

                LogrosE(nombre = "Inventiva", descripcion = "Investiga todas las tecnologías de las tres categorías", IDrareza = 1, imagen= "inventiva.jpg", IDpais =1, guia = "Para conseguir este logro tendras que aumentar mucho la innovación.\n\nPara aumentar la innovación:\n• Crea universidades y logra un buen rendimiento de las mismas\n• Existen compañías que aumentan la innovación (Philips incrementa la inversión máxima en innovación)\n• Fomenta la difusión tecnológica y no la limites con leyes como 'Censura' o 'Aislacionismo'\n• Ten la aprobación necesaria para obtener los rasgos verdes de grupo de interés de 'Fuerzas Armadas', 'Elite intelectual' y 'Industrialistas', que darán más velocidad de investigación semanal"),

                LogrosE(nombre = "Multimillonarios", descripcion = "Ten un PIB nacional de mil millones de libras como mínimo", IDrareza = 1, imagen= "multimillonarios.jpg", IDpais =0, guia = "Debes conseguir que tu PIB llegue a £1,000,000,000.\nLa forma puede ser creativa pero lo más recomendable es:\n• Comenzar con un país con alto PIB facilitará mucho las cosas\n• Reducir gastos innecesarios como rutas comerciales improductivas, salarios innecesariamente altos tanto a la administración como a los militares, métodos de producción improductivos en cada edificio, malgasto de impuestos, acceso al mercado por debajo del 100% y el alto coste de los bienes de construcción, militares y gubernamentales. Debes revisar los gastos adicionales.\n• Aumentar ingresos, por ejemplo con impuestos elevados o impuestos al consumo\n• Industrializar el país, mantener asequibles los bienes de necesidad y crear trabajo para aumentar el pib per capita\n• Fomentar la tasa de natalidad y la inmigración para conseguir más mano de obra\n• Mejorar el sector de la construcción con mejores métodos de producción y más edificios para construir más rápido (te puedes ayudar con el Laissez Faire y un buen fondo de inversión)\n• El éxito de las compañías aumenta el PIB\n• Conquistar estados absorbe el PIB del estado"),

                LogrosE(nombre = "Vox populi", descripcion = "Aprueba una ley con el apoyo de un agitador", IDrareza = 1, imagen= "vox_populi.jpg", IDpais =1, guia = "Consigue un agitador en tu país, fíjate en su ideología y verás qué leyes reespalda. Promulga una de ellas y consigue la aprobación para obtener el logro."),

                LogrosE(nombre = "Más poderoso que la espada", descripcion = "Consigue que el otro bando se eche atrás en una jugada diplomática", IDrareza = 1, imagen= "mas_poderoso_que_la_espada.jpg", IDpais =1, guia = "Antes de que estalle la guerra en una jugada diplomática en la que tu rival está preocupado o inseguro, añade los objetivos de guerra más mortales para tu rival y/o obtén el apoyo de otros países para desequilibrar aún más la cosa"),

                LogrosE(nombre = "¡Borbón para todos!", descripcion = "Como España y consigue un nivel de vida medio de 20 como mínimo sin renunciar a la monarquía", IDrareza = 3, imagen= "borbon_para_todos.jpg", IDpais = 2, guia = "No debes cambiar la monarquía en ningún momento. Evita los movimientos antimonárquicos. Si un líder antimonárquico llega al gobierno podrá pedirte que cambies la ley de la monarquía, no lo harás y perderás legitimidad y aprobación de su grupo de interés. Por ello, controla las ideologías de los grupos.\n\nPara conseguir un nivel de vida alto en España:\n• Empieza a industrializar la península. Centrarte en los territorios incorporados hará que el logro sea mucho más rápido que si intentaras que todos los estados estén bien\n• Haz que suban los salarios de los edificios, subvencionándolos o haciendo que el balance semanal siempre sea positivo\n• Reduce los costos de los bienes de consumo de la población para que puedan ahorrar y mejorar su nivel de vida\n\nImportante: no formes Iberia antes de obtener el logro o lo bloquearás."),

                LogrosE(nombre = "Emperador Norton", descripcion = "Como los EE. UU., conviértete en una monarquía con Joshua Norton como monarca", IDrareza =3, imagen= "emperador_norton", IDpais = 3, guia = "Norton aparecerá como un agitador entre 1860 y 1880 si tienes California incorporada. Sube su popularidad y en cuanto puedas hazlo líder del grupo de interés. Reforma el gobierno poniendo solo al grupo de interés de Norton, aunque sea inaceptable y promulga la ley 'Monarquía'. Cuando se apruebe Norton será el rey."),

                LogrosE(nombre = "Autoritario", descripcion = "Aprueba las leyes de Estado monopartidista, Policía militarizada y Disidencia prohibida", IDrareza = 3, imagen= "autoritario.jpg", IDpais =1, guia = "Este logro es muy difícil de conseguir si eliges un país que históricamente avanza hacia el integralismo como Brasil, donde aparecerán integralistas. Hay países como Nueva Granada o países con historia autoritaria en los que te aparecerán con más frecuencias agitadores, movimientos y líderes autoritarios"),

                LogrosE(nombre = "Vaya ego, lo siento", descripcion = "Une Alemania y haz que Max Stirner gobierne tu nación", IDrareza = 4, imagen= "vaya_ego_lo_siento.jpg", IDpais = 4
                    , guia = "Lo primero de todo es saber quién es Max Stirner. Búscalo en internet e infórmate sobre su existencia. Vamos al juego.\n\n¿Cómo conseguir que Max Stirner aparezca como agitador en nuestra Alemania victoriana? Aparecerá cuando cumplas los siguientes requisitos:\n• Estar entre el 1844 y el 1866\n• Has investigado el Realismo\n• No has investigado el Socialismo\n• Tienes una ranura de agitador vacía\n• Has aprobado la ley Religión del Estado\n• Alemania es una Monarquía o una Teocracia\n• Autocracia u Oligarquía están activas\n• La élite intelectual no está marginada, no está siendo reprimida ni tiene una aprobación por debajo de 0"),

                LogrosE(nombre = "Junta militar", descripcion = "Haz que las Fuerzas Armadas den un golpe de Estado contra el gobierno", IDrareza = 3, imagen= "junta_militar.jpg", IDpais =1,
                    guia = "Para que las Fuerzas armadas lleven a cabo un golpe de Estado:\n• Deben tener un poder considerable (+20% fuerza política)\n• Deben tener menos de cero puntos de aprobación\n• Deben oponerse a los principios de gobernanza o distribución del poder vigentes.\n\nRecomendación: un buen país para realizar este logro sería Ecuador porque ya cuenta desde el principio con un rechazo militar a la ley de Votos por propiedades"),

                LogrosE(nombre = "Cierra la puerta al salir", descripcion = "Haz que un exiliado invitado se convierta en gobernante de tu nación y apruebe la ley de Cierre de fronteras", IDrareza = 4, imagen= "cierra_la_puerta.jpg", IDpais =1, guia = "En general, es facil hacerlo con cualquier país que empiece con muchos campesinos y la ley de Sin Controles de Migración vigente, como EEUU. Después solo queda acoger a un agitador exiliado y promulgar la ley, que contará con un gran apoyo seguramente por parte de los campesinos y la pequeña burguesía."),

                LogrosE(nombre = "A agitar a otra parte", descripcion = "Exilia a un agitador con al menos 100 de popularidad", IDrareza = 1, imagen= "a_agitar_a_otra_parte.jpg", IDpais =1, guia = "Este logro seguramente hará que parte de tu población se radicalice y está pensado para ser ganado en una partida normal puesto que a todos los que le hemos hechado muchas horas a este juego nos ha pasado que ha llegado un agitador indeseable y se ha hecho popular. Vamos a intentar conseguirlo a propósito para completar el reto.\n\nPrimero debemos conseguir un agitador que presione a un grupo de interés fuerte. Cada interacción que tengamos por decisiones debemos priorizar la que le de popularidad a este agitador. Cuando tenga 100 de popularidad (se puede apreciar en la pantalla del personaje) lo exiliamos y completaremos el logro, aunque a ver quien se hace cargo de esos radicales..."),

                LogrosE(nombre = "Ecuánime", descripcion = "Completa el objetivo «Sociedad igualitaria»", IDrareza = 3, imagen= "ecuanime.jpg", IDpais =1, guia = "El mejor consejo es: escoge un país que te guste y lucha por la sociedad igualitaria, es divertido! No pares ni dejes la partida hasta conseguir todos los objetivos que el juego apuntará en tu diario. Estos objetivos son necesarios para completar el modo de juego 'Sociedad Igualitaria'.\n\n¿Quieres más ayuda? De acuerdo aquí van los mejores países para lograr este hito:\n• Francia\n• Rusia\n• China (Dinastia Quing)\n• Mexico\n\nCéntrate en reducir el número de campesinos, aumentar el nivel de vida y mantenerlo por encima de los 20 puntos y el nivel de alfabetizacion por encima de 90%."),

                LogrosE(nombre = "L'Allemagne, c'est Rien", descripcion = "Como Francia, impide que Alemania se unifique hasta 1930", IDrareza = 3, imagen= "lallemagne_cest_rien.jpg", IDpais =5, guia = "El nombre del logro significa en español: 'Alemania no es nada'. El logro es simple, eres Francia y no vas a dejar que Alemania se forme. Para evitarlo puedes aventurarte con dos opciones a elegir entre ellas:\n• Ocupa parte de los 9 estados necesarios para la Confederación Alemana y lucha por mantenerlos\n• Recrea la Confederación del Rin y lucha por su independencia contra los pro-confederación"),

                LogrosE(nombre = "Adiós al hexágono", descripcion = "Completa la anotación en el diario La fronteras naturales de Francia", IDrareza = 3, imagen= "adios_al_hexagono.jpg", IDpais =5,
                    guia = "Completar la anotación del diario 'Las fronteras naturales' requiere la posesión total de todas las patrias francesas, así como de Valonia, Flandes, Renania y Renania del Norte. Así que ya sabes que toca. Conquista todo el territorio perdido de la Francia original."),

                LogrosE(nombre = "Esto nunca acaba", descripcion = "Consolida la dinastía Bonaparte, conviértete en una república y erradica la monarquía", IDrareza = 3, imagen= "esto_nunca_acaba.jpg", IDpais =5,
                    guia = "En el diario de Francia aparece una anotación con las 3 posibles dinastías que disputan la supremacía. Deja que los bonapartidistas tomen el poder cuando intenten volver al trono. Cuando lo consigan, promulga el sufragio universal y convierte a Francia en una Republica Presidencial."),

                LogrosE(nombre = "Euforia", descripcion = "Aprueba la ley de Ateísmo estatal y haz que la élite intelectual sea poderosa", IDrareza = 1, imagen= "euforia.jpg", IDpais =1,
                    guia = "Consigue un gobierno con ideología atea y en el que no esté la iglesia católica. Consigue el apoyo suficiente para aprobar la ley 'Ateísmo de Estado'. Si has hecho todo esto y aún no has conseguido el logro, prueba a aumentar la fuerza política de la Elite Intelectual"),

                LogrosE(nombre = "Paraíso amish", descripcion = "Como nación yanqui, aprueba la ley de Prohibición de la industria antes de 1846 y consigue al menos un nivel de vida medio de 20", IDrareza = 4, imagen= "paraiso_amish.jpg", IDpais =1,
                    guia = "Juega como una nación yanqui, es decir, que su cultura nacional original sea yanqui. Consejo: puede ser cualquier estado yanqui de EEUU o México.\n\nDeberás aprobar la ley de 'Prohibir la industria' antes de 1846 para que el logro se complete. Si no logras conseguir los apoyos necesarios hay un truco: aprueba 'Laissez Faire' y los que estén en contra te ayudarán a promulgar la ley de 'Prohibir la industria'.\n\nPor último lo más fácil: aumentar el nivel de vida hasta 20. Para esto existen guías especializadas pero en pocas palabras haz que a la gente le cueste menos dinero las cosas, aprueba leyes progresistas como subvenciones, prohición de la esclavitud, etc. Si quieres conseguirlo de manera más fácil aún escoge una nación con yacimientos de oro y hazte unas palómitas mientras la gente se vuelve rica con las minas."),

                LogrosE(nombre = "Estandarte cargadito de estrellas", descripcion = "Con los Estados Unidos, consigue tener 100 estados incorporados en tu bandera", IDrareza = 3, imagen= "estandarte_cargadito_de_estrellas.jpg", IDpais =3,
                    guia = "Vamos con este logro que de primeras tiene una pinta intimidante pero que se puede sacar perfectamente.\n\nEmpecemos por los requisitos:\n• Juega como EEUU\n• Incorpora al menos 100 estados\n• Ten aprobada la ley de 'Republica presidencial'\n• No tengas aprobada la ley 'Autocracia'\n\nEste es uno de los logros más difíciles del juego y vamos a poner muchos consejos. Elige los que mejor te parezcan y mucho ánimo.\n\nColonizar estados africanos: en el momento de inicio empieza priorizando la tecnología 'Quinina' y coloniza Kenia, Camerún del Sur y Costa de Márfil. El objetivo es subyugar las naciones africanas (Sokoto, Kongo y los pequeños estados de Etiopía). Consigue la prevención de la malaria para una mayor prosperidad.\n\nSubyugación de América: en el movimiento de inicio subyuga a Texas. Luego es recomendable conquistar Nueva Granada por su posterior crecimiento repentino y, por consecuencia, mayor coste de infamia. Subyuga el resto de Centroamérica. Obtén el Sendero de Oregon y pon rumbo a la subyugación de Perú o Argentina antes de que otra gran potencia revoque sus reclamos sobre la Patagonia y tengas que pegarte con ellos.\n\nConsejos generales:\n• Asegúrate de que para cuando estalle la guerra civil aún no hayas anexionado México y que siga siendo tu súbdito porque, de lo contrario, algunos estados mexicanos sean la patria de Dixie\n• Para que la infamia no sea un obstáculo debes subyugar y luego anexionar e incorporar. Fíjate también en los estados que menos infamia te da colonizarlos."),

                LogrosE(nombre = "Peccavi", descripcion = "Comienza con la Compañía Británica de la India y hazte con el control de los estados de Sindh y Punyab", IDrareza = 3, imagen= "peccavi.jpg", IDpais =6,
                    guia = "Sindh and Bahawalpurse se pueden conquistar el día 1 con los ejércitos iniciales de la India Oriental y el Imperio Sikh en Punjab probablemente aplastará a tus ejércitos, pero ofrecer una obligación a Gran Bretaña suele ser suficiente para que se involucren y los derroten inmediatamente. Realmente ambos estados pueden ser controlados en 1837 de esta manera."),

                LogrosE(nombre = "¡República o muerte!", descripcion = "Como Paraguay, completa las anotaciones en el diario de Expansión de Paraguay y Poblar las Américas", IDrareza = 4, imagen= "republica_o_muerte.jpg", IDpais =7,
                    guia = "Requisitos:\n• Completa la anotación en el diario 'Si Vis Pacem, Fac Bellum'\n• Completa la anotación en el diario 'Repoblando las américas'\n\nConsejo: Activar la anotación del diario 'Si Vis Pacem, Fac Bellum' requiere que no continúes el legado de Francia en el evento 'Reunión en Asunción'."),

                LogrosE(nombre = "Standard Oil", descripcion = "Posee al menos 30 niveles de plataformas petrolíferas en países extranjeros", IDrareza = 2, imagen= "standard_oil.jpg", IDpais =1,
                    guia = "Básicamente elige para jugar una gran potencia y construye plataformas petroliferas en paises extranjeros en los que eventualmente haya petroleo como Venezuela hasta que salte el logro."),

                LogrosE(nombre = "Victoria diplomática", descripcion = "Siendo una gran potencia, ten un lobby a favor de tu país en las demás grandes potencias", IDrareza = 3, imagen= "victoria_diplomatica.jpg", IDpais =1,
                    guia = "Requisitos:\n• Eres una gran potencia\n• Todas las demás grandes Durrapotencias tienen un lobby pro-tupaís\n\nPuedes ser el demonio en persona y simplemente conquistar otras grandes potencias, el logro se activará una vez que seas la única gran potencia. Si no... a hacer mucho la pelota."),

                LogrosE(nombre = "El Gran Juego bien jugado", descripcion = "Completa el objetivo «El Gran Juego»", IDrareza = 3, imagen= "el_gran_juego_bien_jugado.jpg", IDpais =1,
                    guia = "Completa el sub-objetivo final del 'Gran juego' para completarlo."),

                LogrosE(nombre = "Durran Durran", descripcion = "Como Herat, forma Afganistán, posee todos los estados históricos del antiguo Imperio durrani y no seas miembro de ningún bloque de poder dirigido por otro país", IDrareza = 5, imagen= "durran_durran.jpg", IDpais =8,
                    guia = "Teóricamente, puedes conseguir que Gran Bretaña sea tu aliada y te apoye en todo, y tomar el territorio requerido con facilidad. Empieza mejorando las relaciones con Rusia, Gran Bretaña y Compañía de las Indias Orientales. No puedes permitirte que te declaren la guerra. Los otomanos también pueden ser un buen aliado, realmente depende de dónde pongan sus intereses las grandes potencias.\nMaimana es una presa fácil para el inicio. Luego Kandahar. De hecho, puedes incluso empezar una guerra contra Kandahar e influir en Persia, donde obtienen un estado, y tú te quedas con el resto. No te preocupes por tener una alta infamia, es la única manera de hacerlo lo más rápido posible. No puedes permitirte que Persia se expanda más rápido que tú.\nKalat y Makrán son los siguientes, anexiónalos completamente. En ningún momento debes crear súbditos. La Compañía de las Indias Orientales puede empezar una guerra para conquistar ambos, pero se verán limitados por su numero de barcos así que puedes competir con ellos. Al compartir una frontera terrestre después de que Kandahar sea anexionado, no habrá problema en emplear la estrategia de defender-luego-atacar para conquistar ambos fácilmente.\nOmán es fácil, solo toma el puerto comercial y 2 estados divididos en tu territorio. No añadas más objetivos de guerra, ya que no puedes imponerlos en el extranjero sin una armada, que gasta dinero.\nLleva tu infantería de línea a Sindh y Persia para aplastarlos. Sindh es otro muy fácil, ya que solo es un estado. Si puedes meterlos en una guerra solos, entonces es fácil anexarlos completamente. Puedes tomar toda la costa de Persia, así como Mazandarán. No es recomendable tomar Tabriz para no bordear Rusia todavía...\nÚnete a las guerras de Gran Bretaña y C.I.O. tan a menudo como sea posible y adquiere obligaciones si puedes.\nDeclara la guerra a los Estados Truciales por sus puertos en Ormuz. Sin más objetivos de guerra. Trae a cualquier gran potencia que puedas para defenderte de Gran Bretaña. El momento ideal es mientras Gran Bretaña está luchando en una gran guerra. Toma el estado rápidamente y luego defiéndete de las invasiones navales hasta que Gran Bretaña capitule.\nEl próximo objetivo es el Imperio Sikh, que tendrá de aliado a China, a la que tendrás que detener el tiempo suficiente.\nSi el Raj todavía controla el pequeño trozo de Punjab, también lo necesitarás. Toma lo que quede, limpia, aguanta en defensa el tiempo suficiente para que Gran Bretaña pacifique\n\nEstrategia económica: orientada al complejo militar-industrial\n\nEstrategia industrial: construye una industria armamentística.\n\nEstrategia legal: recomendable aprobar la milicia nacional.\n\nEstrategia militar:\n• Despide inmediatamente a todos los generales que tengas y recluta SOLO a aquellos con bonificación de terreno montañoso, estratega defensivo, o, lo más importante, táctico. Cualquiera con 2 o más es un general de 5 estrellas automático para ti. La estrategia es muy simple: defiende primero. Luego, una vez que el ejército enemigo esté diezmado, ataca. Acumula todas las bonificaciones defensivas posibles.\n\nEstrategia tecnológica: investiga tecnologías para beneficiar tu poder militar."),

                LogrosE(nombre = "Hiperpaz", descripcion = "Siendo cualquier país, consigue que Finlandia y Corea formen parte de tu bloque de poder", IDrareza = 3, imagen= "hiperpaz.jpg", IDpais =1,
                    guia = "Es más fácil hacerlo como Rusia; asegúrate de atacar mientras Qing aún sufre de adicción al opio.\n" +
                            "También se puede completar como la bandera de Finlandia o Corea."),

                LogrosE(nombre = "El nuevo orden", descripcion = "Ten un bloque de poder con todas las ranuras llenas", IDrareza = 2, imagen= "el_nuevo_orden.jpg", IDpais =1,
                    guia = "Desbloquear cuatro ranuras principales requiere al menos diez miembros y rango 3 o superior para el bloque de poder."),

                LogrosE(nombre = "Lamebotas", descripcion = "Como súbdito, haz que el lobby a favor del soberano tenga la máxima conciliación", IDrareza = 3, imagen= "lamebotas.jpg", IDpais =1,
                    guia = "Si juegas como Parma, forma un pacto defensivo con Austria, luego inicia una jugada diplomática contra Lucca para obtener derechos de inversión. Influye a Austria hacia tu lado ofreciéndote convertirte en su súbdito, luego solicita apoyo de régimen. Esto debería llevar al lobby pro-austriaco a la máxima apaciguación."),

                LogrosE(nombre = "El ferrocarril del diablo", descripcion = "Completa la anotación en el diario de Explotación de la Amazonia, posee todos los estados amazónicos y construye ferrocarriles en ellos", IDrareza = 4, imagen= "el_ferrocarril_del_diablo.jpg", IDpais =1,
                    guia = "Para Guyana, intenta conquistar/colonizar estados con presencia británica o francesa (pero bajo control de otra nación) y usa 'Estados comerciales'.\nBrasil es el país más obvio, pero cualquier país puede conseguir este logro.\n\nPista: los estados amazónicos son Guyana, Bolívar, Guaviare, Pastaza, Pará, La Paz, Santa Cruz, Maranhão, Amazonas, Acre, Goiás y Mato Grosso."),

                LogrosE(nombre = "SPQR", descripcion = "Como los Estados Pontificios, conviértete en la República Romana y luego forma Italia", IDrareza = 3, imagen= "spqr.jpg", IDpais =9,
                    guia = "Durante la anotación del diario 'Risorgimento', al tener suficientes radicales en tu país, aparecerá el evento Tricolors Over y forzará el sistema democrático, permitiéndote saltar por completo el proceso de reformas lentas.\n" +
                            "Sin embargo, si no se reduce el número de radicales, podrías ser anexado por otro país italiano. Además, ten en cuenta que no es necesario comenzar la partida como los Estados Pontificios, solo ser los Estados Pontificios en algún momento antes de formar Italia. La mecánica del Risorgimento permite que cualquier nación italiana sea anexada por otra, y el jugador cambie a la nación anexionada. Por lo tanto, es posible (aunque improbable) que puedas cambiar a jugar como los Estados Pontificios después de pasar por las potencias italianas y, así, tener suficientes estados para formar Italia."),

                LogrosE(nombre = "La cesta del pan", descripcion = "Aprueba la ley de Agricultura familiar y conviértete en el principal productor de cereales y comestibles", IDrareza = 1, imagen= "la_cesta_del_pan.jpg", IDpais =1,
                    guia = "China e India Oriental son grandes productores de grano debido al gran tamaño de sus granjas de subsistencia y población. También lo es EEUU y además comienzan con la ley 'Reformas agrarias'."),

                LogrosE(nombre = "República bananera", descripcion = "Como nación yanqui o dixie, consigue la máxima prosperidad con la United Fruit Company y ten al menos 75 plantaciones bananeras", IDrareza = 4, imagen= "republica_bananera.jpg", IDpais =1,
                    guia = "Pista: Las Plantaciones de Azúcar son parte de la United Fruit Company pero no cuentan para los 75 niveles de construcción necesarios para el logro. Sin embargo, una combinación de Plantaciones de Azúcar y Plantaciones de Banano se puede utilizar para llevar a la empresa a 200 de prosperidad."),

                LogrosE(nombre = "Atiza cómo cotiza", descripcion = "Ten tres empresas al máximo de prosperidad al mismo tiempo", IDrareza = 1, imagen= "atiza_como_cotiza.jpg", IDpais =1,
                    guia = "Simplemente aumenta la productividad de los edificios de tus empresas."),

                LogrosE(nombre = "Culto a la razón", descripcion = "Aprueba la ley de Ateísmo de Estado y consigue ser el líder de un bloque de poder ideológico con al menos 10 miembros", IDrareza =3, imagen= "culto_a_la_razon.jpg", IDpais =1,
                    guia = "Puede que un agitador ateo llegue a una gran potencia y lleve al país a eliminar su bloque de poder para crear un bloque de poder ideológico."),

                LogrosE(nombre = "Declaración de independencia", descripcion = "Comenzando como nación súbdita, libérate de las cadenas de tu soberano", IDrareza = 2, imagen= "declaracion_de_independencia.jpg", IDpais =1,
                    guia = "Los súbditos otomanos se liberan automáticamente si los otomanos fracasan en el Tanzimat. Hanóver está casi garantizado que se independizará poco después de que comience el juego. Si no, lucha por la independencia de tu súbdito favorito."),

                LogrosE(nombre = "Aún hay esperanza", descripcion = "Como Cracovia, forma Polonia-Lituania y completa la anotación en el diario de Expansión de la Mancomunidad", IDrareza = 4, imagen= "aun_hay_esperanza.jpg", IDpais =10,
                    guia = "Este es un desafío súper divertido con muchas guerras agotadoras. Próximamente subiremos la guía!"),

                LogrosE(nombre = "El día de la Federación", descripcion = "Forma la Federación de los Andes", IDrareza = 3, imagen= "el_dia_de_la_federacion.jpg", IDpais =1,
                    guia = "Próximamente subiremos la guía!"),

                LogrosE(nombre = "¡Prepárate!", descripcion = "Mantente preparado y evita una hambruna durante una condición de cosecha de alta intensidad", IDrareza = 2, imagen= "preparate.jpg", IDpais =1,
                    guia = "Próximamente subiremos la guía!"),

                LogrosE(nombre = "La restauración Meiji", descripcion = "Como Japón, completa las anotaciones en el diario relativas a la restauración antes de 1912", IDrareza = 2, imagen= "la_restauracion_de_meiji.jpg", IDpais =11,
                    guia = "Próximamente subiremos la guía!"),

                LogrosE(nombre = "Belle époque", descripcion = "Comienza con Francia, consigue el PIB y la generación de innovación más altos de todo el mundo", IDrareza = 1, imagen= "belle_epoque.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Yo no voté a Pedro", descripcion = "Como Brasil, cambia el gobierno a una república e implanta el sufragio universal", IDrareza = 1, imagen= "yo_no_vote_a_pedro.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Ve hacia el oeste, joven", descripcion = "Como los Estados Unidos de América, hazte con California, Oregón y Washington, y consigue una población de 250 000 habitantes o superior en cada estado", IDrareza = 1, imagen= "ve_hacia_el_oeste_joven.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El protectorado occidental", descripcion = "Comienza con la dinastía Qing, consigue un puerto abierto en Francia, Alemania, las Islas británicas, Iberia e Italia", IDrareza = 1, imagen= "el_protecctorado_occidental.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "La Comuna de París", descripcion = "Como Francia, consigue una república de consejos y ten una economía planificada", IDrareza = 1, imagen= "la_comuna_de_paris.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Cosmopolita", descripcion = "Ten 10 culturas no principales presentes en tu país y que todos los colectivos que las componen disfruten de aceptación total", IDrareza = 1, imagen= "cosmopolita.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "La ambición de Mehmet Alí", descripcion = "Comienza con Egipto, crea Arabia y hazte con Tracia Oriental", IDrareza = 1, imagen= "la_ambicion_de_mehme_tali.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El hombre sano de Europa", descripcion = "Como los otomanos, conviértete en la mayor potencia con una sanidad pública al nivel máximo", IDrareza = 1, imagen= "el_hombre_sano_de_europa.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Resurgimiento de los Habsburgo", descripcion = "Como Austria, hazte con Silesia; Prusia debe ser una potencia menor o inferior en rango", IDrareza = 1, imagen= "resurgimiento_de_los_habsburgo.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El Gran Juego", descripcion = "Como Rusia, hazte con toda la región de Asia Central", IDrareza = 1, imagen= "el_gran_juego.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Anarquía en el Reino Unido", descripcion = "Como Gran Bretaña, consigue una forma de gobierno anarquista", IDrareza = 1, imagen= "anarquia_en_el_reino_unido.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Territorio americano", descripcion = "Comienza con el Territorio Indígena, consigue que Estados Unidos sea tu súbdito con no más de tres estados", IDrareza = 1, imagen= "territorio_americano.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Promesas rotas", descripcion = "Con Italia, únete a una jugada diplomática contra dos o más de tus aliados", IDrareza = 1, imagen= "promesas_rotas.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Conferencia de Berlín", descripcion = "Comienza con Prusia, crea Alemania y ten bajo tu control 10 estados en África como mínimo", IDrareza = 1, imagen= "conferencia_de_berlin.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Soy escandinavo", descripcion = "Crea la nación de Escandinavia", IDrareza = 1, imagen= "soy_escandinavo.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Magnate", descripcion = "Completa el objetivo «Dominación económica»", IDrareza = 1, imagen= "magnate.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Aprendizaje", descripcion = "Completa el objetivo «Aprende a jugar»", IDrareza = 1, imagen= "aprendizaje.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Colombia bien grandota", descripcion = "Crea la Gran Colombia y hazte con todo el terreno de las regiones estratégicas de Gran Colombia, los Andes y La Plata", IDrareza = 1, imagen= "colombia_bien_grandota.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Puerto de opio", descripcion = "Ten un puerto de nivel 8 como mínimo y exporta 2500 unidades de opio como mínimo a mercados extranjeros", IDrareza = 1, imagen= "puerto_de_opio.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Ni pizca de gracia", descripcion = "Como Gran Bretaña, expulsa a los diplomáticos franceses mientras mantengas relaciones cordiales o superiores", IDrareza = 1, imagen= "ni_pizca_de_gracia.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Campaña de lectura", descripcion = "Comienza como una nación con menos del 20 % de alfabetización y alcanza un 95 %", IDrareza = 1, imagen= "campana_de_lectura.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Revolución", descripcion = "Cambia al bando revolucionario durante una guerra civil y gana el conflicto subsiguiente", IDrareza = 1, imagen= "revolucion.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Déspota ilustrado", descripcion = "Ten farolas eléctricas en todos los estados siendo una autocracia", IDrareza = 1, imagen= "despota_ilustrado.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Abajo la servidumbre", descripcion = "Comienza con una nación con servidumbre y aprueba la Ley de Derechos Laborales para la Protección de los Trabajadores", IDrareza = 1, imagen= "abajo_la_servidumbre.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "La misión de Salomón", descripcion = "Crea la nación de Etiopía", IDrareza = 1, imagen= "la_mision_de_salomon.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Hegemonía", descripcion = "Completa el objetivo «Hegemonía»", IDrareza = 1, imagen= "hegemonia.png", IDpais =1, guia = ""),

                LogrosE(nombre = "Tres hurras", descripcion = "Crea la nación de Alemania\n", IDrareza = 1, imagen= "tres_hurras.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Risorgimento", descripcion = "Crea la nación de Italia\n", IDrareza = 1, imagen= "risorgimiento.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Nuestras palabras se ven respaldadas", descripcion = "Ten a Gandhi como jefe de Estado mientras tienes una infamia superior a 100\n", IDrareza = 1, imagen= "nuestras_palabras_se_ven_respaldadas.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El hombre que pudo reinar", descripcion = "Unifica Afganistán como Kafiristán bajo el mando de Josiah Harlan\n", IDrareza = 1, imagen= "el_hombre_que_pudo_reinar.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Ni te acerques", descripcion = "Como país con al menos el 10 % de su PIB en manos de una potencia extranjera, nacionaliza todos los edificios e impide que sean privatizados durante 12 años íntegros\n", IDrareza = 1, imagen= "ni_te_acerques.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Reino ermitaño", descripcion = "Como Corea, actúa ante las peticiones del movimiento donghak\n", IDrareza = 1, imagen= "reino_ermitano.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Folkhemmet", descripcion = "Siendo Suecia, promulga un Estado corporativo y ten ministerios de Seguridad Social, Salud y Seguridad Laboral de nivel 5\n", IDrareza = 1, imagen= "folkhemmet.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El verdadero movimiento", descripcion = "Tiene un movimiento comunista con un apoyo superior al 50 %\n", IDrareza = 1, imagen= "el_verdadero_movimiento.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "ProleCorp", descripcion = "Como república de consejos con economía planificada, consigue que una compañía alcance la prosperidad máxima\n", IDrareza = 1, imagen= "prole_corp.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Azadi", descripcion = "Siendo el Imperio mogol, completa la anotación en el diario «Prisionero del fuerte rojo», expulsa a los británicos y somete a toda la India a tu control\n", IDrareza = 1, imagen= "azadi.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Adiós a las castas", descripcion = "Promulga medidas de discriminación positiva como un país que tenga el sistema de castas de la India británica\n", IDrareza = 1, imagen= "adios_a_las_castas.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Al límite", descripcion = "Siendo el Punjab, haz que mueran cuatro gobernantes durante la anotación en el diario Soberanía sij, antes de completarla con éxito\n", IDrareza = 1, imagen= "al_limite.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Lo has estado pidiendo doce años", descripcion = "Privatiza todos los edificios e impide que sean propiedad del estado o de trabajadores durante 12 años íntegros", IDrareza = 1, imagen= "lo_has_estado_pidiendo_doce_anos.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Iranzamin", descripcion = "Como Persia, completa la anotación en el diario «La frontera oriental» y consigue una tasa de alfabetización del 80 %\n", IDrareza = 1, imagen= "iranzamin.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Honor y vida", descripcion = "Como Circasia, completa la anotación en el diario «Honor antes que vida»\n", IDrareza = 1, imagen= "honor_y_vida.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Ahora mando yo", descripcion = "Mírame. Como miembro de un bloque de poder, obtén la victoria en una lucha por el liderazgo del bloque", IDrareza = 1, imagen= "ahora_mando_yo.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Piratini, no mini", descripcion = "Comienza como Piratini o Grão-Para y consigue un PIB superior al de Brasil", IDrareza = 1, imagen= "piratini_no_mini.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Desteapta-te, Române!", descripcion = "Como nación rumana, forma Rumanía y posee directamente todos los estados con tierras natales rumanas", IDrareza = 1, imagen= "desteaptate_romane.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "¡Viva la Confederación!", descripcion = "Como Bolivia, forma con éxito la Confederación Perú-Boliviana", IDrareza = 1, imagen= "viva_la_confederacion.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Estado Novo", descripcion = "Como Brasil, haz que Getulio Vargas sea el gobernante de la nación y completa la anotación en el diario de Nueva República", IDrareza = 1, imagen= "estado_novo.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Magnánimo", descripcion = "Como Brasil, completa la anotación en el diario de Monarca magnánimo y preserva la monarquía", IDrareza = 1, imagen= "magnanimo.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Aplasta la Comuna", descripcion = "Como Francia, sofoca la rebelión de la Comuna de París", IDrareza = 1, imagen= "aplasta_la_comuna.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "México manifiesto", descripcion = "Como México, hazte con la costa del Pacífico, las Grandes Llanuras y Texas, y alcanza un rango de poder superior al de los Estados Unidos de América", IDrareza = 1, imagen= "mexico_manifiesto.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Menores, no mineros", descripcion = "Comienza con Lanfang, incorpora todos los estados de Borneo y ten la Ley de Educación Primaria Obligatoria", IDrareza = 1, imagen= "menores_no_mineros.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "El regreso de los bárbaros", descripcion = "Comienza con Argelia, reconquista Argel y conviértete en una potencia importante", IDrareza = 1, imagen= "el_regreso_de_los_barbaros.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Esto sij que es un imperio", descripcion = "Comienza con el Imperio sij y subyuga a Gran Bretaña", IDrareza = 1, imagen= "esto_sij_que_es_un_imperio.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Luxemburgo de lujo", descripcion = "Comienza con Luxemburgo, conviértete en el mayor productor de ropa de lujo, muebles de lujo y porcelana", IDrareza = 1, imagen= "luxemburgo_lujoso.jpg", IDpais =1, guia = ""),

                LogrosE(nombre = "Perkeletankki", descripcion = "Comienza con Finlandia y produce al menos 100 tanques a la semana", IDrareza = 1, imagen= "perkeletankki.jpg", IDpais =1, guia = "")
            )
        }

    }
}