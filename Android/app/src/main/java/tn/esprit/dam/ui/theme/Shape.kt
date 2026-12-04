package tn.esprit.dam.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Shape system matching the design guide
val Shapes = Shapes(
    // Small components (chips, small buttons)
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    
    // Medium components (inputs, cards, standard buttons)
    medium = RoundedCornerShape(16.dp),
    
    // Large components (large cards, modals)
    large = RoundedCornerShape(24.dp),
    
    // Extra large components (hero cards, major sections)
    extraLarge = RoundedCornerShape(32.dp)
)

// Additional custom shapes for specific use cases
object CustomShapes {
    val buttonShape = RoundedCornerShape(16.dp)
    val inputShape = RoundedCornerShape(12.dp)
    val cardShape = RoundedCornerShape(24.dp)
    val heroCardShape = RoundedCornerShape(32.dp)
    val chipShape = RoundedCornerShape(20.dp)
    val iconShape = RoundedCornerShape(16.dp)
    val smallIconShape = RoundedCornerShape(12.dp)
}
