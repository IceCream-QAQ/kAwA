package checks

import AwAUI.UI.Component
import AwAUI.UI.NodeList
import System.Reflection.BindingFlags
import System.Type
import awaui.kotlin.KComponent
import awaui.kotlin.UiScope
import samples.TaskRow

// Guard the runtime boundary, in addition to checking native output and object identity.
// This does not try to infer arbitrary program semantics from type names.
fun thinAdapter() {
    val scope = UiScope::class as Type
    // DotKt can expose the generic class literal as the generated star-projection
    // interface. Walk a real subclass to inspect the storage type instead.
    val literal = KComponent::class as Type
    val component = (TaskRow::class as Type).BaseType!!.GetGenericTypeDefinition()
    println("KComponent literal=${literal.FullName}, interface=${literal.IsInterface}, CLR base=${component.FullName}")
    val fields = BindingFlags.DeclaredOnly or BindingFlags.Instance or
        BindingFlags.Public or BindingFlags.NonPublic
    check(scope.GetFields(fields).single().FieldType == (NodeList::class as Type))
    check(component.BaseType == (Component::class as Type))
    check(component.GetFields(fields).single().FieldType.IsGenericParameter)
    val references = scope.Assembly.GetReferencedAssemblies().map { it.Name!! }
    check("AwAUI.UI" in references)
    check(references.all {
        it == "AwAUI.UI" || it == "DotKt.Stdlib" || it == "netstandard" || it.startsWith("System.")
    }) { "Unexpected core dependency: $references" }
}
