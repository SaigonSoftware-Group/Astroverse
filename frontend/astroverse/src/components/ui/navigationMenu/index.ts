import NavigationMenu from './NavigationMenu.vue'
import NavigationMenuList from './NavigationMenuList.vue'
import NavigationMenuItem from './NavigationMenuItem.vue'
import NavigationMenuContent from './NavigationMenuContent.vue'
import NavigationMenuTrigger from './NavigationMenuTrigger.vue'
import NavigationMenuLink from './NavigationMenuLink.vue'
import NavigationMenuIndicator from './NavigationMenuIndicator.vue'
import NavigationMenuViewport from './NavigationMenuViewport.vue'

// Export the navigationMenuTriggerStyle function
const navigationMenuTriggerStyle = () => 
  "group inline-flex h-10 w-max items-center justify-center rounded-md bg-background px-4 py-2 text-sm font-medium transition-colors hover:bg-accent hover:text-accent-foreground focus:bg-accent focus:text-accent-foreground focus:outline-none disabled:pointer-events-none disabled:opacity-50 data-[active]:bg-accent/50 data-[state=open]:bg-accent/50";

export {
  navigationMenuTriggerStyle,
  NavigationMenu,
  NavigationMenuList,
  NavigationMenuItem,
  NavigationMenuContent,
  NavigationMenuTrigger,
  NavigationMenuLink,
  NavigationMenuIndicator,
  NavigationMenuViewport
}