.class public final Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;
.super Ljava/lang/Object;
.implements Lw0/i;

.field public static INSTANCE:Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;

.method static constructor <clinit>()V
    .locals 0
    invoke-static {}, Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;->refresh()V
    return-void
.end method

# Compose compares the scale object when deciding whether to redraw loaded artwork.
.method public static refresh()V
    .locals 1
    new-instance v0, Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;
    invoke-direct {v0}, Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;-><init>()V
    sput-object v0, Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;->INSTANCE:Lcom/jeremykenedy/firetv/ui/SmartArtworkScale;
    return-void
.end method

.method private constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public a(JJ)J
    .locals 1
    invoke-static {p1, p2, p3, p4}, Lcom/jeremykenedy/firetv/ui/FeaturedCardSize;->smartFill(JJ)Z
    move-result v0
    if-eqz v0, :fit
    sget-object v0, Lw0/h;->a:Lw0/J;
    goto :scale
    :fit
    sget-object v0, Lw0/h;->b:Lw0/J;
    :scale
    invoke-virtual {v0, p1, p2, p3, p4}, Lw0/J;->a(JJ)J
    move-result-wide p1
    return-wide p1
.end method
