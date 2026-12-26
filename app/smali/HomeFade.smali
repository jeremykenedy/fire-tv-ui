.class public final Lcom/jeremykenedy/firetv/ui/HomeFade;
.super Lcom/jeremykenedy/firetv/ui/WallpaperIdle;

.field private static final amount:LN/g0;

.method static constructor <clinit>()V
    .locals 2
    const/high16 v0, 0x3f800000
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
    move-result-object v0
    sget-object v1, LN/T;->l:LN/T;
    invoke-static {v0, v1}, LN/d;->M(Ljava/lang/Object;LN/I0;)LN/g0;
    move-result-object v0
    sput-object v0, Lcom/jeremykenedy/firetv/ui/HomeFade;->amount:LN/g0;
    return-void
.end method

.method public constructor <init>()V
    .locals 0
    invoke-direct {p0}, Lcom/jeremykenedy/firetv/ui/WallpaperIdle;-><init>()V
    return-void
.end method

.method public opacity(F)V
    .locals 1
    sget-object v0, Lcom/jeremykenedy/firetv/ui/HomeFade;->amount:LN/g0;
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;
    move-result-object p1
    invoke-virtual {v0, p1}, LN/g0;->setValue(Ljava/lang/Object;)V
    return-void
.end method

.method public static scale(F)F
    .locals 1
    sget-object v0, Lcom/jeremykenedy/firetv/ui/HomeFade;->amount:LN/g0;
    invoke-virtual {v0}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Float;
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F
    move-result v0
    mul-float/2addr p0, v0
    return p0
.end method

.method public clearHome(Landroid/app/Activity;)Z
    .locals 2
    check-cast p1, Lcom/jeremykenedy/firetv/ui/MainActivity;
    iget-object v0, p1, Lcom/jeremykenedy/firetv/ui/MainActivity;->A:LQ3/T3;
    if-eqz v0, :busy
    invoke-virtual {v0}, LQ3/T3;->M()Z
    move-result v1
    if-nez v1, :busy
    iget-object v1, v0, LQ3/T3;->m0:LN/g0;
    invoke-virtual {v1}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    if-eq v1, p1, :busy
    iget-object v1, v0, LQ3/T3;->J0:LN/g0;
    invoke-virtual {v1}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    if-eq v1, p1, :busy
    iget-object v1, v0, LQ3/T3;->K0:LN/g0;
    invoke-virtual {v1}, LN/g0;->getValue()Ljava/lang/Object;
    move-result-object v1
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
    if-eq v1, p1, :busy
    const/4 v0, 0x1
    return v0
    :busy
    const/4 v0, 0x0
    return v0
.end method

.method public static visible()Z
    .locals 2
    const/high16 v0, 0x3f800000
    invoke-static {v0}, Lcom/jeremykenedy/firetv/ui/HomeFade;->scale(F)F
    move-result v0
    const/4 v1, 0x0
    cmpl-float v0, v0, v1
    return v0
.end method
