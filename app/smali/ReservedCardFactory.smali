.class public final Lcom/jeremykenedy/firetv/ui/ReservedCardFactory;
.super Ljava/lang/Object;
.implements Ln4/c;

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    return-void
.end method

.method public b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1
    check-cast p1, Landroid/content/Context;
    invoke-static {p1}, Lcom/jeremykenedy/firetv/ui/ReservedCard;->create(Landroid/content/Context;)Landroid/view/View;
    move-result-object v0
    return-object v0
.end method
